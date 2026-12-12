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

/** Wires the framework-free domain and application classes as Spring beans. */
@Configuration(proxyBeanMethods = false)
class ApplicationConfiguration {

    /** "Today" is the date of this clock in the server's time zone. */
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
