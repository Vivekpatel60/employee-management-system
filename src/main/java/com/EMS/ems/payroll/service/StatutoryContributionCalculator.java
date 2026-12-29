package com.EMS.ems.payroll.service;
import com.EMS.ems.payroll.entity.PayrollLineItem;
import com.EMS.ems.payroll.entity.StatutoryPolicy;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
@Component
class StatutoryContributionCalculator {    
    public BigDecimal wageBase(StatutoryPolicy policy, BigDecimal basic, BigDecimal gross, BigDecimal ctc) {
        return switch (policy.getWageBasis()) {
            case BASIC -> basic;
            case GROSS_EARNINGS -> gross;
            case CTC -> ctc;
        };
    }

    
    public BigDecimal calculate(BigDecimal base, BigDecimal rate, BigDecimal fixed,
                                StatutoryPolicy.CalculationMode mode) {
        return switch (mode) {
            case RATE -> base.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            case FIXED -> fixed.setScale(2, RoundingMode.HALF_UP);
            case RATE_PLUS_FIXED -> base.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    .add(fixed).setScale(2, RoundingMode.HALF_UP);
            case MANUAL -> BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        };
    }

    
    public void snapshot(PayrollLineItem line, StatutoryPolicy policy, BigDecimal base, BigDecimal rate) {
        line.setStatutoryPolicyId(policy.getId());
        line.setStatutoryRuleVersion(policy.getRuleVersion());
        line.setStatutoryWageBase(base);
        line.setStatutoryRate(rate);
        line.setStatutoryJurisdiction(policy.getJurisdictionCode());
        line.setStatutoryTier(policy.getTierCode());
        line.setStatutorySourceReference(policy.getSourceReference());
    }
}
