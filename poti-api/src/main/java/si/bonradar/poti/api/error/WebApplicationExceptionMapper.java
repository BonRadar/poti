package si.bonradar.poti.api.error;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Napake ogrodja JAX-RS (400, 404, 405 …) obdržijo svoj status, telo pa je Problem. */
@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException e) {
        var status = isInvalidParameter(e) ? Response.Status.BAD_REQUEST : e.getResponse().getStatusInfo();
        var type = switch (status.getStatusCode()) {
            case 400 -> "bad-request";
            case 404 -> "not-found";
            default -> "http-" + status.getStatusCode();
        };
        return Problems.response(status, type, null, uriInfo.getRequestUri().getPath());
    }

    /**
     * Po specifikaciji JAX-RS neuspešna pretvorba parametra (npr. "abc" v Double) vrže
     * NotFoundException z vzrokom pretvorbe. Neobstoječa pot vzroka nima.
     * Pogodba za napačno obliko parametra zahteva 400.
     */
    private static boolean isInvalidParameter(WebApplicationException e) {
        return e instanceof NotFoundException && e.getCause() != null;
    }
}
