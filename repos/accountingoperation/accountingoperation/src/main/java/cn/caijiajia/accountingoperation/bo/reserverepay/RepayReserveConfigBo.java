package cn.caijiajia.accountingoperation.bo.reserverepay;

import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.util.DateUtil;
import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Setter
@Getter
public class RepayReserveConfigBo {

  /**
   * 线下还款-匹配失效时间，单位：分钟
   */
  private Integer expireMinutes = 60;

  /**
   * 线下还款-要发送的邮箱，多个以逗号分割
   */
  private String emailAddress;

  /**
   * 邮箱内容的url
   */
  private String emailUrl;

  /**
   * 线下还款-短信链接
   */
  private String smsUrl;

  /**
   * 调账工单审批的部门配置.
   */
  private List<String> orgNames = Lists.newArrayList("信贷中台研发部","测试部门");

  /**
   * 跳过资方的订单.
   */
  private List<String> skipDockingOrders = Lists.newArrayList();

  /**
   * 系统异常，RE成功，AO状态未更新.
   */
  private List<String> forceQueryRepayEngine = Lists.newArrayList();

  /**
   * 跳过校验账期处理中.
   */
  private List<String> skipCheckStmtUid = Lists.newArrayList();

  /**
   * 销账逻辑修改灰度控制
   */
  private List<String> chargeOffGrayUidList = Lists.newArrayList();

  /**
   * 试算调用方法开关：open-调用新的试算方法，close-调用老的试算方法
   */
  private String newTrialMethod = Constants.OPEN;

  /**
   * 订单制，一次提交订单的数量阈值
   */
  private Integer submitOrderNumber = 10;

  /**
   * 提交RE节点，失败重试上限次数
   */
  private Long exceptionNum = 30L;

  /**
   * 新老线下还款，RE调AO，依赖循环调用的开关,
   * OPEN：默认开启-保持现状相互调用，CLONE：系统解偶，AO->RE还款后直接还款
   */
  private String reCallAo = Constants.OPEN;

  /**
   * 约定期内（天）未还款自动调增-页面展示的开关：close-默认关闭open-打开
   */
  private String expireDayAutoAdjustSwitch = Constants.CLOSE;

  /**
   * 约定期内（天）未还款自动调增-页面展示的指定订单号
   */
  private List<String> expireDayAutoAdjustOrders = Lists.newArrayList();

  /**
   * 约定期内（天）未还款自动调增
   */
  private Integer expireDayAutoAdjust = null;

  /**
   * 账单制部分还款灰度uid
   */
  private List<String> grayBillUidList = Lists.newArrayList();

  /**
   * 账单制部分还款开关：close-默认关闭open-打开
   */
  private String isBillPart = Constants.CLOSE;

  /**
   * 是否发送他人代付失败短信
   */
  private boolean sendOtherPayFailSwitch = false;

  /**
   * 挂账退款是否走银企退款
   */
  private boolean chargeRefundFlag = false;

  /**
   * 账单制repayFront校验开关：close-默认关闭open-打开
   */
  private String isRepayFrontCheck = Constants.CLOSE;

  /**
   * 账单制打包校验开关：
   * close-默认关闭
   * open，且满足packageNoCheckUidList -打开
   */
  private String isPackageCheck = Constants.CLOSE;

  /**
   * 账期制打包校验开关
   */
  private List<String> packageNoCheckUidList;

  /**
   * 试算结果排除调整分期开关
   */
  private boolean excludeTrialRespAdjustPlan = false;


  /**
   * 他人代还判断新逻辑开关
   */
  private boolean isSelfRepayNew = false;

  public Date expireTime(){
    // 当天的末尾时间减去失效的分钟
    return new Date(DateUtil.getEndOfToday().getTime() - expireMinutes * 60 * 1000);
  }
}
