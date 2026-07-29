package cn.caijiajia.accountingoperation.service.point;

import cn.caijiajia.accountingoperation.domain.PointAdjustWorkDetail;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.UserProxy;
import cn.caijiajia.accountingoperation.repository.point.PointAdjustWorkDetailRepository;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.user.common.resp.UserVo;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;

/**
 * @description: 异步处理Service
 * @author: xiajiyun
 * @createDate: 2022-10-13 8:26 下午
 */
@Service
@Slf4j
public class AsyncUpdateNameService {

    @Autowired
    private PointAdjustWorkDetailRepository pointAdjustWorkDetailRepository;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Autowired
    private UserProxy userProxy;

    public void updateName(String batchNo) {
        List<PointAdjustWorkDetail> pointAdjustWorkDetails = pointAdjustWorkDetailRepository.getPointAdjustWorkList(batchNo);
        if (CollectionUtils.isEmpty(pointAdjustWorkDetails)) {
            return;
        }

        ExecutorService executorService = new ThreadPoolExecutor(5, 5, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>());
        try {
            ArrayList<AsyncPointUpdateName> asyncPointUpdateNames = Lists.newArrayList(Collections2.transform(
                    pointAdjustWorkDetails, pointAdjustWorkDetail -> new AsyncPointUpdateName(pointAdjustWorkDetail, personasFeignClientProxy, userProxy, pointAdjustWorkDetailRepository)));
            executorService.invokeAll(asyncPointUpdateNames);
        } catch (Exception e) {
            log.error("异步更新用户名称, 处理异常", e);
        } finally {
            executorService.shutdown();
        }
    }

    @AllArgsConstructor
    public static class AsyncPointUpdateName implements Callable<Integer> {

        private PointAdjustWorkDetail pointAdjustWorkDetail;
        private PersonasFeignClientProxy personasFeignClientProxy;
        private UserProxy userProxy;
        private PointAdjustWorkDetailRepository pointAdjustWorkDetailRepository;

        @Override
        public Integer call() {
            if (StringUtils.isNotBlank(pointAdjustWorkDetail.getName())) {
                return null;
            }
            String uid = pointAdjustWorkDetail.getUid();
            String customerNo = pointAdjustWorkDetail.getCustomerNo();

            // 获取客户信息
            UserVo userInfo = null;
            CustomerInfoRes customerInfoRes = null;
            String name = "";
            if (!StringUtils.isAllBlank(uid, customerNo)) {
                customerInfoRes = personasFeignClientProxy.getCustomerInfoRes(uid, customerNo);
                if (Objects.nonNull(customerInfoRes)) {
                    name = customerInfoRes.getName();
                }
                if (Objects.isNull(customerInfoRes) && StringUtils.isNotBlank(uid)) {
                    userInfo = userProxy.getUserInfoNoException(uid);
                    name = Objects.isNull(userInfo) ? "" : userInfo.getNickname();
                }
            }

            if (StringUtils.isNotBlank(name)) {
                return pointAdjustWorkDetailRepository.updateNameById(pointAdjustWorkDetail.getId(), name);
            }
            return null;
        }

    }

}
