package spring.academy.restful;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import static org.apache.coyote.http11.Constants.a;

@SpringBootApplication
public class SpringAcademyRestfulLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAcademyRestfulLabApplication.class, args);
    }

}
