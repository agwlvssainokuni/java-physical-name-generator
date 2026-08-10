package cherry.pnamegen.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import picocli.CommandLine;

@SpringBootApplication
public class PnamegenCliApplication {

    private int exitCode;

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(PnamegenCliApplication.class, args)));
    }

    @Bean
    CommandLineRunner run(ConvertCommand convertCommand, CommandLine.IFactory factory) {
        return args -> exitCode = new CommandLine(convertCommand, factory).execute(args);
    }

    @Bean
    ExitCodeGenerator exitCodeGenerator() {
        return () -> exitCode;
    }
}
