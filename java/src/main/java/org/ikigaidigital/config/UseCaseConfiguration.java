package org.ikigaidigital.config;

import org.ikigaidigital.TimeDepositCalculator;
import org.ikigaidigital.application.GetTimeDepositsUseCase;
import org.ikigaidigital.application.TimeDepositRepository;
import org.ikigaidigital.application.UpdateBalancesUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the framework-free domain and application classes into Spring. */
@Configuration(proxyBeanMethods = false)
class UseCaseConfiguration {

    @Bean
    TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator();
    }

    @Bean
    UpdateBalancesUseCase updateBalancesUseCase(TimeDepositRepository timeDeposits, TimeDepositCalculator calculator) {
        return new UpdateBalancesUseCase(timeDeposits, calculator);
    }

    @Bean
    GetTimeDepositsUseCase getTimeDepositsUseCase(TimeDepositRepository timeDeposits) {
        return new GetTimeDepositsUseCase(timeDeposits);
    }
}
