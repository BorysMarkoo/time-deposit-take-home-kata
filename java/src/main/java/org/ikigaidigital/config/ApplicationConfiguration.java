package org.ikigaidigital.config;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.service.GetTimeDepositsService;
import org.ikigaidigital.application.service.UpdateBalancesService;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Domain and application classes stay framework-free, so their beans are declared here. */
@Configuration(proxyBeanMethods = false)
class ApplicationConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator();
    }

    @Bean
    GetTimeDepositsUseCase getTimeDepositsUseCase(TimeDepositRepository repository) {
        return new GetTimeDepositsService(repository);
    }

    @Bean
    UpdateBalancesUseCase updateBalancesUseCase(TimeDepositRepository repository, TimeDepositCalculator calculator,
                                                Clock clock) {
        return new UpdateBalancesService(repository, calculator, clock);
    }
}
