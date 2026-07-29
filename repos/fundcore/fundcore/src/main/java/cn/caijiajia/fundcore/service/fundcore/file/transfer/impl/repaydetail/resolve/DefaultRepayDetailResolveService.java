package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 默认实现类，不做任何事
 *
 * @Author wangjingyuan
 * @Date 2019-08-28 19:14
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultRepayDetailResolveService implements IRepayDetailResolveService {


    @Override
    public List<String> getStagePlans(Date execDt) {
        return null;
    }
}
