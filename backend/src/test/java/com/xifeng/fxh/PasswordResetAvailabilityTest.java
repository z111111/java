package com.xifeng.fxh;

import com.xifeng.fxh.controller.PasswordResetController;
import com.xifeng.fxh.service.PasswordResetService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class PasswordResetAvailabilityTest {
    @Test
    void localResetControllerNeedsExplicitSwitchAndDevWithoutProd() {
        for (String[] profiles : new String[][]{{"prod"}, {"dev", "prod"}, {"dev"}}) {
            for (boolean enabled : new boolean[]{false, true}) {
                new ApplicationContextRunner()
                        .withUserConfiguration(PasswordResetController.class)
                        .withBean(PasswordResetService.class, () -> mock(PasswordResetService.class))
                        .withInitializer(context -> context.getEnvironment().setActiveProfiles(profiles))
                        .withPropertyValues("fxh.sms.local-enabled=" + enabled)
                        .run(context -> assertThat(context.containsBean("passwordResetController"))
                                .isEqualTo(enabled && profiles.length == 1 && profiles[0].equals("dev")));
            }
        }
    }
}
