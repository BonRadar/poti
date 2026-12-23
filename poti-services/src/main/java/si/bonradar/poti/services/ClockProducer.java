package si.bonradar.poti.services;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import java.time.Clock;
import java.time.ZoneId;

/** Ura kot zrno CDI, da jo lahko testi zamenjajo s fiksno. */
public class ClockProducer {

    @Produces
    @Singleton
    Clock clock() {
        return Clock.system(ZoneId.of("Europe/Ljubljana"));
    }
}
