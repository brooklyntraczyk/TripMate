package __ps_5.group_planner.trip.service.ai;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.ai.dto.AiChatMessageDto;
import __ps_5.group_planner.ai.entity.AiChatMessage;
import __ps_5.group_planner.ai.mapper.AiChatMessageMapper;
import __ps_5.group_planner.ai.repository.AiChatMessageRepository;
import __ps_5.group_planner.ai.request.CompromiseRequest;
import __ps_5.group_planner.ai.request.CreateAiChatMessageRequest;
import __ps_5.group_planner.ai.request.ItineraryRequest;
import __ps_5.group_planner.ai.request.UpdateAiChatMessageRequest;
import __ps_5.group_planner.ai.service.AiChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiChatServiceTest {

    @Mock
    private AiChatMessageRepository aiChatMessageRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private AiChatMessageMapper aiChatMessageMapper;

    @InjectMocks
    private AiChatService aiChatService;

    private Account mockAccount;
    private AiChatMessage mockChatMessage;
    private AiChatMessageDto mockChatDto;

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setUsername("testUser");

        mockChatMessage = new AiChatMessage();
        mockChatMessage.setId(10L);
        mockChatMessage.setAccount(mockAccount);
        mockChatMessage.setUserMessage("Test query");
        mockChatMessage.setAiMessage("Test AI response");
        mockChatMessage.setTimestamp(LocalDateTime.now());

        mockChatDto = new AiChatMessageDto();
        mockChatDto.setId(10L);
        mockChatDto.setUserMessage("Test query");
        mockChatDto.setAiMessage("Test AI response");
    }

    private void stubBasicChatClient() {
        doReturn(chatClientBuilder).when(chatClientBuilder).defaultSystem(anyString());
        doReturn(chatClient).when(chatClientBuilder).build();
        doReturn(requestSpec).when(chatClient).prompt();
        doReturn(requestSpec).when(requestSpec).user(anyString());
        doReturn(callResponseSpec).when(requestSpec).call();
        doReturn("Mocked AI Response").when(callResponseSpec).content();
    }

    private void stubChatClientWithTools() {
        stubBasicChatClient();
        doReturn(requestSpec).when(requestSpec).toolNames(anyString(), anyString(), anyString());
    }

    private void stubChatClientWithItineraryTools() {
        stubBasicChatClient();
        doReturn(requestSpec).when(requestSpec).toolNames(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void whenGetChatById_thenReturnDto() {
        when(aiChatMessageRepository.findById(10L)).thenReturn(Optional.of(mockChatMessage));
        when(aiChatMessageMapper.toDto(mockChatMessage)).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.getChatById(10L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(10L);
        verify(aiChatMessageRepository, times(1)).findById(10L);
    }

    @Test
    void whenGetAllUserChats_thenReturnList() {
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageRepository.findByAccountUsernameOrderByTimestampAsc("testUser"))
                .thenReturn(List.of(mockChatMessage));
        when(aiChatMessageMapper.toDto(mockChatMessage)).thenReturn(mockChatDto);

        List<AiChatMessageDto> results = aiChatService.getAllUserChats("testUser");

        assertThat(results).hasSize(1);
        verify(aiChatMessageRepository, times(1)).findByAccountUsernameOrderByTimestampAsc("testUser");
    }

    @Test
    void whenCreateChat_thenReturnDto() {
        CreateAiChatMessageRequest request = new CreateAiChatMessageRequest();
        request.setMessage("Hello AI");

        stubChatClientWithTools();
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageMapper.toEntity(request)).thenReturn(mockChatMessage);
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(mockChatMessage)).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.createChat(request, "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }

    @Test
    void whenUpdateChat_thenReturnDto() {
        UpdateAiChatMessageRequest request = new UpdateAiChatMessageRequest();
        request.setMessage("Updated query");

        stubChatClientWithTools();
        when(aiChatMessageRepository.findById(10L)).thenReturn(Optional.of(mockChatMessage));
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(mockChatMessage)).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.updateChat(10L, request, "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }

    @Test
    void whenUpdateChatForbidden_thenThrowAccessDenied() {
        UpdateAiChatMessageRequest request = new UpdateAiChatMessageRequest();
        when(aiChatMessageRepository.findById(10L)).thenReturn(Optional.of(mockChatMessage));

        assertThatThrownBy(() -> aiChatService.updateChat(10L, request, "wrongUser"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void whenDeleteChatById_thenSuccess() {
        when(aiChatMessageRepository.findById(10L)).thenReturn(Optional.of(mockChatMessage));

        aiChatService.deleteChatById(10L, "testUser");

        verify(aiChatMessageRepository, times(1)).delete(mockChatMessage);
    }

    @Test
    void whenGetSuggestionsAndSave_thenReturnDto() {
        stubBasicChatClient();
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(any(AiChatMessage.class))).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.getSuggestionsAndSave("Paris", "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }

    @Test
    void whenGetPackingListAndSave_thenReturnDto() {
        stubBasicChatClient();
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(any(AiChatMessage.class))).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.getPackingListAndSave("Paris", "Summer", "Hiking", "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }

    @Test
    void whenGenerateItineraryAndSave_thenReturnDto() {
        ItineraryRequest request = new ItineraryRequest();
        request.setDays(3);
        request.setDestination("Paris");
        request.setInterests("Wine Tasting");

        stubChatClientWithItineraryTools();
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(any(AiChatMessage.class))).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.generateItineraryAndSave(request, "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }

    @Test
    void whenResolveCompromiseAndSave_thenReturnDto() {
        CompromiseRequest request = new CompromiseRequest();
        request.setConflictingIdeas(String.valueOf(List.of("Museums", "Beaches")));

        stubBasicChatClient();
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(any(AiChatMessage.class))).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.resolveCompromiseAndSave(request, "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }

    @Test
    void whenSaveSpecializedChat_thenReturnDto() {
        when(accountRepository.findByUsername("testUser")).thenReturn(Optional.of(mockAccount));
        when(aiChatMessageRepository.save(any(AiChatMessage.class))).thenReturn(mockChatMessage);
        when(aiChatMessageMapper.toDto(any(AiChatMessage.class))).thenReturn(mockChatDto);

        AiChatMessageDto result = aiChatService.saveSpecializedChat("Query", "Response", "testUser");

        assertThat(result).isNotNull();
        verify(aiChatMessageRepository, times(1)).save(any(AiChatMessage.class));
    }
}