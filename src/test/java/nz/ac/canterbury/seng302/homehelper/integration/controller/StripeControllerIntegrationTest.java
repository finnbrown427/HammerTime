package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import nz.ac.canterbury.seng302.homehelper.controller.StripeController;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = StripeController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = nz.ac.canterbury.seng302.homehelper.configs.GlobalModelAttributes.class
        ))
@AutoConfigureMockMvc(addFilters = false)
class StripeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPaymentIntent_returnsClientSecret() throws Exception {
        PaymentIntent fakeIntent = mock(PaymentIntent.class);
        when(fakeIntent.getClientSecret()).thenReturn("cs_test_123");

        try (MockedStatic<PaymentIntent> mockedPI = Mockito.mockStatic(PaymentIntent.class)) {
            mockedPI.when(() -> PaymentIntent.create(any(PaymentIntentCreateParams.class)))
                    .thenReturn(fakeIntent);

            mockMvc.perform(post("/api/payment/create-payment-intent")
                            .param("amount", "500")) // cents
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.clientSecret", is("cs_test_123")));
        }
    }

}


