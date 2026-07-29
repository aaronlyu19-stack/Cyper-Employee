package cn.caijiajia.fundcore.service.fundcore.batch;

import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CommonRefundService extends BatchHandleTaskService{

    @Autowired
    protected TransLogService transLogService;




}
