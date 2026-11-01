package __ps_5.group_planner.account.controller;

import __ps_5.group_planner.account.request.AccountLoginRequest;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.account.security.accounts.AccountDetails;
import __ps_5.group_planner.account.security.jwt.JwtAuthenticationResponse;
import __ps_5.group_planner.account.security.jwt.JwtUtils;
import __ps_5.group_planner.account.service.AccountService;
import __ps_5.group_planner.exception.AlreadyExistsException;
import __ps_5.group_planner.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication Controller", description = "Endpoints for authentication")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AccountService accountService;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    @Operation(summary = "Register an account", description = "Creates an account given the request body.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Account registered",
                    content = @Content(schema = @Schema(implementation = JwtAuthenticationResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Unique values for fields have already been taken in the database"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Auto-login attempt failed after registration"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The request body sent is invalid"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Server error")
    })
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody CreateAccountRequest request) {
        try {
            accountService.createAccount(request);

            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            AccountDetails userDetails = (AccountDetails) auth.getPrincipal();

            String token = jwtUtils.generateToken(userDetails);

            JwtAuthenticationResponse authenticationResponse = new JwtAuthenticationResponse(token);

            return ResponseEntity.ok(new ApiResponse("Created account successfully!", authenticationResponse));
        } catch (AlreadyExistsException e) {
            return ResponseEntity.status(CONFLICT).body(new ApiResponse(e.getMessage(), null));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(UNAUTHORIZED).body(new ApiResponse("Authentication failed after account creation", null));
        } catch (Exception e) {
            e.printStackTrace(); // Logs full stack trace to tmux stdout
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Login an account", description = "Given a request body, logs in the user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Login success",
                    content = @Content(schema = @Schema(implementation = JwtAuthenticationResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Username or password is incorrect"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "The request body sent is invalid")
    })
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody AccountLoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            AccountDetails userDetails = (AccountDetails) auth.getPrincipal();

            String token = jwtUtils.generateToken(userDetails);

            JwtAuthenticationResponse authenticationResponse = new JwtAuthenticationResponse(token);

            return ResponseEntity.ok(new ApiResponse("Login successful", authenticationResponse));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(UNAUTHORIZED).body(new ApiResponse("Invalid username or password", null));
        }
    }
}