package si.bonradar.poti.api.error;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import si.bonradar.poti.services.exceptions.UpstreamUnavailableException;

/** Napaka zunanjega ponudnika (LPP) → 502. */
@Provider
public class UpstreamUnavailableMapper implements ExceptionMapper<UpstreamUnavailableException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(UpstreamUnavailableException e) {
        return Problems.response(Response.Status.BAD_GATEWAY, "upstream-unavailable",
                "The transit data provider is not available.", uriInfo.getRequestUri().getPath());
    }
}
