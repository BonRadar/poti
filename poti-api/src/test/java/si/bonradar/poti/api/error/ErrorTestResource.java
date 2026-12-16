package si.bonradar.poti.api.error;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import si.bonradar.poti.services.exceptions.UpstreamUnavailableException;

/** Vir samo za teste: vsaka metoda sproži eno vrsto napake. */
@Path("/error-test")
public class ErrorTestResource {

    @GET
    @Path("/validation")
    public String validation(@QueryParam("lat") @NotNull @DecimalMax("90") Double lat,
                             @QueryParam("lon") @NotNull Double lon) {
        return "ok";
    }

    @GET
    @Path("/number")
    public String number(@QueryParam("value") Double value) {
        return "ok";
    }

    @GET
    @Path("/upstream")
    public String upstream() {
        throw new UpstreamUnavailableException("LPP did not respond", null);
    }

    @GET
    @Path("/unexpected")
    public String unexpected() {
        throw new IllegalStateException("secret internal detail");
    }
}
