package com.luck.report.web.config;

import com.luck.report.web.locale.ReportLocaleConfigurer;
import com.luck.report.web.locale.ReportLocaleRegistrar;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 多语言自动配置，启动时收集并执行所有 ReportLocaleConfigurer。
 */
@Configuration
public class ReportLocaleAutoConfiguration {

    @Bean
    ReportLocaleInitializer reportLocaleInitializer(ObjectProvider<ReportLocaleConfigurer> configurers) {
        return new ReportLocaleInitializer(configurers);
    }

    static class ReportLocaleInitializer implements SmartInitializingSingleton {

        private final ObjectProvider<ReportLocaleConfigurer> configurers;

        ReportLocaleInitializer(ObjectProvider<ReportLocaleConfigurer> configurers) {
            this.configurers = configurers;
        }

        @Override
        public void afterSingletonsInstantiated() {
            ReportLocaleRegistrar registrar = new ReportLocaleRegistrar();
            configurers.orderedStream().forEach(c -> c.configure(registrar));
        }
    }
}
