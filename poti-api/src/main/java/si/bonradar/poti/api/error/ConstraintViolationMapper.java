package si.bonradar.poti.api.error;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Comparator;

/** Kršitve validacije → 422 z vsemi napakami naenkrat (Quarkus privzeto vrne 400). */
@Provider
public class ConstraintViolationMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final Response.StatusType UNPROCESSABLE_CONTENT = new Response.StatusType() {
        @Override public int getStatusCode() { return 422; }
        @Override public Response.Status.Family getFamily() { return Response.Status.Family.CLIENT_ERROR; }
        @Override public String getReasonPhrase() { return "Unprocessable Content"; }
    };

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException e) {
        var errors = e.getConstraintViolations().stream()
                .map(v -> new Problem.ValidationError(lastNode(v), v.getMessage()))
                .sorted(Comparator.comparing(Problem.ValidationError::pointer))
                .toList();
        return Problems.response(UNPROCESSABLE_CONTENT, "validation", "Request parameters are invalid.",
                uriInfo.getRequestUri().getPath(), errors);
    }

    /** Iz poti "getRoute.originLat" vrne le ime parametra "originLat". */
    private static String lastNode(ConstraintViolation<?> violation) {
        String name = null;
        for (Path.Node node : violation.getPropertyPath()) {
            name = node.getName();
        }
        return name;
    }
}
