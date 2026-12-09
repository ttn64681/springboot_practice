package com.example.wms;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {com.example.wms.WmsApplication.class, DiAndProxyDemoTest.Demo.class})
class DiAndProxyDemoTest {

    interface Notifier { String send(String msg); }

    static class EmailNotifier implements Notifier { public String send(String m) { return "email:" + m; } }
    static class SmsNotifier implements Notifier { public String send(String m) { return "sms:" + m; } }

    static class Counter { final AtomicInteger calls = new AtomicInteger(); }

    static class SlowLookup {
        final Counter counter;
        SlowLookup(Counter c) { counter = c; }
        @Cacheable("demo")
        public String find(String key) { counter.calls.incrementAndGet(); return key.toUpperCase(); }
        public String findTwiceInternally(String key) { find(key); return find(key); }   // self-invocation
    }

    static class Prototype { }

    @Configuration
    static class Demo {
        @Bean @Primary Notifier email() { return new EmailNotifier(); }
        @Bean Notifier sms() { return new SmsNotifier(); }
        @Bean Counter counter() { return new Counter(); }
        @Bean SlowLookup slowLookup(Counter c) { return new SlowLookup(c); }
        @Bean @Scope("prototype") Prototype proto() { return new Prototype(); }
    }

    @Autowired Notifier defaultNotifier;
    @Autowired @Qualifier("sms") Notifier smsNotifier;
    @Autowired SlowLookup lookup;
    @Autowired Counter counter;
    @Autowired org.springframework.context.ApplicationContext ctx;

    @Test
    void primaryAndQualifier() {
        assertThat(defaultNotifier.send("hi")).isEqualTo("email:hi");
        assertThat(smsNotifier.send("hi")).isEqualTo("sms:hi");
    }

    @Test
    void scopes() {
        assertThat(ctx.getBean(Counter.class)).isSameAs(ctx.getBean(Counter.class));       // singleton
        assertThat(ctx.getBean(Prototype.class)).isNotSameAs(ctx.getBean(Prototype.class)); // prototype
    }

    @Test
    void cacheWorksThroughProxyButNotOnSelfCall() {
        int before = counter.calls.get();
        lookup.find("abc");
        lookup.find("abc");
        assertThat(counter.calls.get() - before).isEqualTo(1);   // second call served from cache

        before = counter.calls.get();
        lookup.findTwiceInternally("xyz");
        assertThat(counter.calls.get() - before).isEqualTo(2);   // internal calls bypass the proxy
    }
}
