package lmax;

import java.io.File;

public class LmaxDemo {
    public static void main(String[] args) throws Exception {
        File file = File.createTempFile("orders", ".journal");
        file.deleteOnExit();

        PositionService live = new PositionService();
        try (LmaxPipeline pipeline = new LmaxPipeline(1024, new Journal(file), live)) {
            for (int i = 0; i < 100_000; i++) pipeline.submit(i % 2 == 0 ? "AAA" : "BBB", i % 3 == 0 ? -5 : 10);
        }
        System.out.println("live:      " + live.positions());

        PositionService recovered = new PositionService();
        Journal.replay(file, recovered);
        System.out.println("recovered: " + recovered.positions());
    }
}
