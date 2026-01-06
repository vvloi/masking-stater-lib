package com.preschool.maskingstarter.logger;

import feign.RequestTemplate;
import feign.codec.Encoder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Type;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractLoggingEncoderTest {

    @Mock
    private Encoder delegate;

    @Mock
    private RequestTemplate requestTemplate;

    private TestLoggingEncoder encoder;
    private boolean onBeforeEncodeCalled;
    private boolean exceptionThrown;

    class TestLoggingEncoder extends AbstractLoggingEncoder {
        @Override
        protected void onBeforeEncode(Object body, Type bodyType, RequestTemplate template) throws Exception {
            onBeforeEncodeCalled = true;
            if (exceptionThrown) {
                throw new RuntimeException("Test exception");
            }
        }
    }

    @BeforeEach
    void setUp() {
        encoder = new TestLoggingEncoder();
        encoder.setDelegate(delegate);
        onBeforeEncodeCalled = false;
        exceptionThrown = false;
    }

    @Test
    void encode_shouldCallOnBeforeEncode() {
        Object body = "test body";
        Type bodyType = String.class;

        encoder.encode(body, bodyType, requestTemplate);

        verify(delegate).encode(body, bodyType, requestTemplate);
        assert onBeforeEncodeCalled : "onBeforeEncode should be called";
    }

    @Test
    void encode_shouldCallDelegate_evenWhenOnBeforeEncodeThrowsException() {
        exceptionThrown = true;
        Object body = "test body";
        Type bodyType = String.class;

        encoder.encode(body, bodyType, requestTemplate);

        verify(delegate).encode(body, bodyType, requestTemplate);
        assert onBeforeEncodeCalled : "onBeforeEncode should be called even if it throws";
    }

    @Test
    void encode_shouldNotMutatePayload() {
        Object body = "original";
        Type bodyType = String.class;

        encoder.encode(body, bodyType, requestTemplate);

        verify(delegate).encode(body, bodyType, requestTemplate);
        verifyNoMoreInteractions(requestTemplate);
    }

    @Test
    void setDelegate_shouldSetDelegate() {
        Encoder newDelegate = mock(Encoder.class);
        encoder.setDelegate(newDelegate);

        Object body = "test";
        Type bodyType = String.class;

        encoder.encode(body, bodyType, requestTemplate);

        verify(newDelegate).encode(body, bodyType, requestTemplate);
        verifyNoInteractions(delegate);
    }
}
