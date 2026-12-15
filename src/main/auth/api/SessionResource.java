package auth.api;

import auth.application.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/sessions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {
    private final LoginUseCase loginUseCase;

    public SessionResource(LoginUseCase loginUseCase) { this.loginUseCase = loginUseCase; }

    @POST
    public Response login(LoginRequest request) {
        LoginCommand command = request == null
                ? new LoginCommand(null, null)
                : new LoginCommand(request.email(), request.password());
        LoginOutput output = loginUseCase.execute(command);
        return Response.status(Response.Status.CREATED)
                .entity(new LoginResponse(output.playerId(), output.token()))
                .build();
    }
}
