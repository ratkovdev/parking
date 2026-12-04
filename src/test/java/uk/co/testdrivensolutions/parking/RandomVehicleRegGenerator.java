package uk.co.testdrivensolutions.parking;

import uk.co.testdrivensolutions.parking.model.VehicleReg;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class RandomVehicleRegGenerator {
    private static final String LETTERS = "ABCDEFGHJKLMNOPRSTUVWXY";
    private static final String DIGITS = "0123456789";

    private static char pick(String source, Random random) {
        return source.charAt(random.nextInt(source.length()));
    }

    public static VehicleReg next() {
        return next(ThreadLocalRandom.current());
    }

    public static List<VehicleReg> distinct(int count) {
        Set<VehicleReg> regs = new HashSet<>();
        while (regs.size() < count) {
            regs.add(next());
        }
        return List.copyOf(regs);
    }

    public static VehicleReg next(Random random) {
        var reg = new StringBuilder(7)
                .append(pick(LETTERS, random))
                .append(pick(LETTERS, random))
                .append(pick(DIGITS, random))
                .append(pick(DIGITS, random))
                .append(pick(LETTERS, random))
                .append(pick(LETTERS, random))
                .append(pick(LETTERS, random));
        return VehicleReg.fromString(reg.toString());
    }

}
