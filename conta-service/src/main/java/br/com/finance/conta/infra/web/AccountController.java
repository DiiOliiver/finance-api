package br.com.finance.conta.infra.web;

import br.com.finance.conta.application.port.in.CreateAccountUseCase;
import br.com.finance.conta.application.port.in.GetAccountUseCase;
import br.com.finance.conta.domain.model.AccountId;
import br.com.finance.conta.infra.web.mapper.AccountWebMapper;
import br.com.finance.conta.infra.web.request.CreateAccountRequest;
import br.com.finance.conta.infra.web.response.AccountHttpResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/accounts")
class AccountController {

    // Preenchido pelo gateway a partir do token validado (E10); o cliente nunca informa o userId no corpo.
    static final String USER_ID_HEADER = "X-User-Id";

    private final CreateAccountUseCase createAccount;
    private final GetAccountUseCase getAccount;

    AccountController(CreateAccountUseCase createAccount, GetAccountUseCase getAccount) {
        this.createAccount = createAccount;
        this.getAccount = getAccount;
    }

    @PostMapping
    @Operation(summary = "Create an account")
    @ApiResponse(responseCode = "201", description = "Account created")
    @ApiResponse(responseCode = "400", description = "Invalid request",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Business rule violated",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    ResponseEntity<AccountHttpResponse> create(
            @RequestHeader(USER_ID_HEADER) UUID userId, @Valid @RequestBody CreateAccountRequest request) {
        var account = createAccount.create(AccountWebMapper.toCommand(userId, request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(account.id())
                .toUri();
        return ResponseEntity.created(location).body(AccountWebMapper.toHttpResponse(account));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an account by id")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "400", description = "Invalid id",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Account not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    AccountHttpResponse get(@PathVariable UUID id) {
        return AccountWebMapper.toHttpResponse(getAccount.get(AccountId.of(id)));
    }
}
