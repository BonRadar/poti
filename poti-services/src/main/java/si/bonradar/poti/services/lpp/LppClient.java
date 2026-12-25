package si.bonradar.poti.services.lpp;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import java.io.File;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/** Odjemalec LPP. Naslov in časovne omejitve so v konfiguraciji pod ključem {@code lpp}. */
@RegisterRestClient(configKey = "lpp")
public interface LppClient {

    /** Prenese datoteko GTFS v začasno datoteko. */
    @GET
    @Path("/gtfs/feed.zip")
    File downloadGtfs();
}
