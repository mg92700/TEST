package com.mkyong;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
public class TestApplication {

    @Test
    public void testDefaultProfile(CapturedOutput output) {
        Application.main(new String[0]);
        assertThat(output.getOut()).contains("Today is sunny day!");
    }

    @Test
    public void testRainingProfile(CapturedOutput output) {
        System.setProperty("spring.profiles.active", "raining");
        Application.main(new String[0]);
        assertThat(output.getOut()).contains("Today is raining day!");
    }

    @Test
    public void testRainingProfile_withDoption(CapturedOutput output) {
        Application.main(new String[]{"--spring.profiles.active=raining"});
        assertThat(output.getOut()).contains("Today is raining day!");
    }

    @AfterEach
    public void after() {
        System.clearProperty("spring.profiles.active");
    }

}
