package cn.caijiajia.payment.service.datamanage;

import cn.caijiajia.payment.form.QueryMessageInfoForm;
import cn.caijiajia.payment.global.LogOperationType;
import cn.caijiajia.payment.repository.dto.TransFailedMessageInfo;
import cn.caijiajia.payment.repository.dto.TransFailedMessageInfoExample;
import cn.caijiajia.payment.repository.dto.TransFailedMessageMaintenanceLog;
import cn.caijiajia.payment.repository.master.TransFailedMessageInfoMapper;
import cn.caijiajia.payment.repository.master.TransFailedMessageMaintenanceLogMapper;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.TransactionUtil;
import cn.caijiajia.payment.vo.PageInfoVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by LiLinZhi
 * Date: 17/9/22
 * Time: 上午12:20
 * Version: 1.0
 */
@Slf4j
@Service
public class TransMessageService {

    @Autowired
    private TransFailedMessageInfoMapper transFailedMessageInfoMapper;

    @Autowired
    private DataSourceTransactionManager transactionManager;

    @Autowired
    private TransFailedMessageMaintenanceLogMapper transFailedMessageMaintenanceLogMapper;

    public void addNewFailedMessage(final String channel, final String channelMessage, final String selfMessage,
                                    final String operator) {
        TransactionUtil transactionUtil = new TransactionUtil() {
            @Override
            public <T> void excute(T t) {
                TransFailedMessageInfo newFailedMessage = new TransFailedMessageInfo();
                newFailedMessage.setChannel(StringUtils.left(channel, 50));
                newFailedMessage.setChannelMessage(StringUtils.left(channelMessage, 200));
                newFailedMessage.setSelfMessage(StringUtils.left(selfMessage, 200));
                transFailedMessageInfoMapper.insertSelective(newFailedMessage);

                TransFailedMessageMaintenanceLog maintenanceLog = new TransFailedMessageMaintenanceLog();
                maintenanceLog.setFailedMessageId(newFailedMessage.getId());
                maintenanceLog.setChannel(StringUtils.left(channel, 50));
                maintenanceLog.setChannelMessage(StringUtils.left(channelMessage, 200));
                maintenanceLog.setSelfMessageAfter(StringUtils.left(selfMessage, 200));
                maintenanceLog.setOperator(operator);
                maintenanceLog.setOperationType(LogOperationType.ADD.toString());
                transFailedMessageMaintenanceLogMapper.insertSelective(maintenanceLog);
            }
        };
        transactionUtil.transaction(transactionManager, null);
    }

    public PageInfoVo getFailedMessageList(QueryMessageInfoForm form) {
        String channel = form.getChannel();
        String channelMessage = form.getChannelMessage();
        String selfMessage = form.getSelfMessage();
        Date addDate = form.getAddDate();

        TransFailedMessageInfoExample example = new TransFailedMessageInfoExample();
        TransFailedMessageInfoExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(channel)) {
            criteria.andChannelEqualTo(channel);
        }
        if (StringUtils.isNotBlank(channelMessage)) {
            criteria.andChannelMessageLike("%" + channelMessage + "%");
        }
        if (StringUtils.isNotBlank(selfMessage)) {
            criteria.andSelfMessageLike("%" + selfMessage + "%");
        }
        if (addDate != null) {
            criteria.andCreatedAtBetween(DateUtil.getStartTimeOfDay(addDate), DateUtil.getEndTimeOfDay(addDate));
        }
        example.setOrderByClause("channel, updated_at DESC");

        PageHelper.startPage(form.getPageNo(), form.getPageSize());
        List<TransFailedMessageInfo> failedMessageList = transFailedMessageInfoMapper.selectByExample(example);
        PageInfo pageInfo = new PageInfo<>(failedMessageList);

        PageInfoVo pageInfoVo = new PageInfoVo();
        BeanUtils.copyProperties(pageInfo, pageInfoVo);
        pageInfoVo.setList(failedMessageList);
        return pageInfoVo;
    }

}
