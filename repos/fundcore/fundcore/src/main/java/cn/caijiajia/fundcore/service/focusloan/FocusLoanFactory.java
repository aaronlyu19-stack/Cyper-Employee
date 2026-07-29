package cn.caijiajia.fundcore.service.focusloan;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author 黄士民
 * @date 2024/8/29 17:10
 */
@Component
public class FocusLoanFactory {

    @Autowired
    private List<AbstractFocusLoanService> focusLoanServiceList;

    /**
     * 寻找小贷处理类
     *
     * @param creditScene 场景
     * @return
     */
    public AbstractFocusLoanService findFocusLoanService(String creditScene) {
        return focusLoanServiceList.stream()
                .filter(focusLoan -> focusLoan.getCreditScene().name().equals(creditScene))
                .findFirst()
                .orElseThrow(() -> new CjjClientException(ErrorResponse.NOT_SUPPORTED_CODE, "未找到授信场景实现类"));
    }
}
