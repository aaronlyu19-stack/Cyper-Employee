package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

import static cn.caijiajia.accountingoperation.common.constants.Constants.Error.Client.MANUAL_DEDUCTION_INVALID_USER_INFO;

/**
 * date 2019/11/28
 * time 下午2:40
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class ManualRepayService {
    public void validateLoginUserRole(String uid) {
        if (StringUtil.isEmpty(uid)) {
            throw new CjjClientException(423, MANUAL_DEDUCTION_INVALID_USER_INFO);
        }

        List<String> userRoleList = ParameterThreadLocal.getEnterpriseValues();
        if (CollectionUtils.isEmpty(userRoleList)) {
            userRoleList = Arrays.asList(AccountingOperationUtil.SHUHE);
        }
        String searchUserRole = AccountingOperationUtil.getUserCompanyCode(uid);
        log.info("the request base param list as below: uid is {}, userRoleList is {}, searchUserRole is {}", uid, userRoleList, searchUserRole);
        if (!userRoleList.contains(searchUserRole)) {
            throw new CjjClientException(423, Constants.Error.Client.REPAYMENT_TRIAL_NO_PERMISSION);
        }
    }
}
