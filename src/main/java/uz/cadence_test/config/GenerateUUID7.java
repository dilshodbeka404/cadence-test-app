package uz.cadence_test.config;

import com.fasterxml.uuid.Generators;
import lombok.experimental.UtilityClass;

@UtilityClass
public final class GenerateUUID7 {

    public static String getId() {
        return Generators.timeBasedEpochRandomGenerator().generate().toString();
    }
}
