package cn.caijiajia.payment.bo;

import lombok.Data;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 对账汇总信息类
 * <p>
 * 线程安全：兼容多线程对账
 * <p>
 * Created by huchaofeng on 2017/5/5.
 */
@Data
public class ReconSummary {

    private AtomicInteger hbTotalCount;
    private AtomicLong hbTotalTotalAmount;

    private AtomicInteger thirdPartyTotalCount;
    private AtomicLong thirdPartyTotalTotalAmount;

    private AtomicInteger diffCount;

    private AtomicInteger successCount;
    private AtomicLong successTotalAmount;

    private AtomicInteger hbSingleOutCount;
    private AtomicLong hbSingleOutAmount;

    private AtomicInteger thirdPartySingleOutCount;
    private AtomicLong thirdPartySingleOutAmount;

    public ReconSummary() {
        hbTotalCount = new AtomicInteger(0);
        hbTotalTotalAmount = new AtomicLong(0);

        thirdPartyTotalCount = new AtomicInteger(0);
        thirdPartyTotalTotalAmount = new AtomicLong(0);

        diffCount = new AtomicInteger(0);

        successCount = new AtomicInteger(0);
        successTotalAmount = new AtomicLong(0);

        hbSingleOutCount = new AtomicInteger(0);
        hbSingleOutAmount = new AtomicLong(0);

        thirdPartySingleOutCount = new AtomicInteger(0);
        thirdPartySingleOutAmount = new AtomicLong(0);

    }

}
