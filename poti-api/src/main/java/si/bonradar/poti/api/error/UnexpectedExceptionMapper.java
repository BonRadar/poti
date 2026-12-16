package si.bonradar.poti.api.error;

import io.quarkus.logging.Log;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Vsaka druga napaka → 500 brez podrobnosti; vzrok gre le v log. */
@Provider
public class UnexpectedExceptionMapper implements ExceptionMapper<Exception> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Exception e) {
        Log.error("Unexpected error", e);
        return Problems.response(Response.Status.INTERNAL_SERVER_ERROR, "internal-error", null,
                uriInfo.getRequestUri().getPath());
    }
}
