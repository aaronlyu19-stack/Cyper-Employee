package cn.caijiajia.fundcore.service.fundcore.file.imagetransfer;

import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 胡彪
 * @date 2020-03-05
 */
@Service
public class DstPathServiceFactory {
    @Autowired
    private List<DstPathService> dstPathServices;

    public DstPathService getService(String bank) {
        return ServiceSupportUtils.getAnalysisService(dstPathServices, BankEnum.valueOf(bank), null);
    }
}
