package com.mamadou.scolaire.service.sms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class SmsServiceTest {

    private SmsProvider provider;
    private SmsService smsService;

    @BeforeEach
    void init() {
        provider = mock(SmsProvider.class);
        smsService = new SmsService(provider);
    }

    @Test
    void shouldNormalizeSenegalesePhoneNumbers() {
        assertThat(smsService.normaliser("77 123 45 67")).isEqualTo("+221771234567");
        assertThat(smsService.normaliser("221771234567")).isEqualTo("+221771234567");
        assertThat(smsService.normaliser("00221771234567")).isEqualTo("+221771234567");
        assertThat(smsService.normaliser("abc")).isNull();
    }

    @Test
    void shouldNotSendWhenDisabled() {
        ReflectionTestUtils.setField(smsService, "enabled", false);
        smsService.send("771234567", "Test");
        verify(provider, never()).send("+221771234567", "Test");
    }

    @Test
    void shouldSendWhenEnabled() {
        ReflectionTestUtils.setField(smsService, "enabled", true);
        smsService.send("771234567", "Test");
        verify(provider).send("+221771234567", "Test");
    }
}
