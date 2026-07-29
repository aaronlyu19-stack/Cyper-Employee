package cn.sunline.cls.base.facility.helper;

import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import javax.annotation.PostConstruct;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.cls.base.facility.gateway.SeqClientGateway;
import cn.sunline.cls.base.facility.gateway.SeqData;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import cn.sunline.cls.param.enums.AcctType;
import cn.sunline.common.KC;

/**
 * 生成借据号 32位
 */
@Service
public class BillNoGenerate {
	public static final String CONTRACT_NO_SEQ = "lc_contract_no_seq";

	private Logger logger = LoggerFactory.getLogger(getClass());
	public final static String DEFAULT_FIXED_CHARACTER = "0";
	
	/**
	 * 机器id
	 */
	@Value("#{env['node.id']?:'1'}")
	protected String nodeId = "1";
	
	/**
	 * 进程ID
	 */
	@Value("#{env['process.id']?:'0001'}")
	protected String processId = "0001";
	
	
	/**
	 * 上次时间  yyyyMMddhhmmss
	 */
	protected String lastTimeStr;
	
	protected String cacheValue;
	
	/**
	 * 序号段
	 */
	protected AtomicInteger seqHolder = new AtomicInteger(0);
	
	private Object BLOCK = new Object();
	
	private static String SPILT = "\\.";


	@Autowired
	private SeqClientGateway seqClient;
	
	/**
	 * 生成32位借据号
	 * 产品简码（8） + yyyyMMddhhmmss（14位）+ nodeId（机器id 1位）+ processId（进程id 4位）+ seq（5位）
	 * @return
	 */
	public String genBillNo(String productCd){
		String dateTimeStr = "";
		synchronized (BLOCK) {
			dateTimeStr = KC.date.format(new Date(), "yyyyMMddHHmmss");
			if(!StringUtils.equals(lastTimeStr, dateTimeStr)){
				seqHolder.set(0); // 秒数已不等 重置seq
				lastTimeStr = dateTimeStr;
			};
		}
		int seq = seqHolder.getAndIncrement();
		if(seq > 99999){
			logger.warn("生成billNo时，seq超限，必须增加billNo位数");
			seqHolder.set(0);
			seq = seqHolder.getAndIncrement();
		}
	
		StringBuilder sb = new StringBuilder(20);
		sb.append(fixedRightString(productCd, 8)).append(dateTimeStr).append(this.cacheValue).append(fixedLeftString("" + seq, 5));
		return sb.toString();
	}
	
	/**
	 * 生成账户号
	 * 账户类型（溢缴款：D） + yyyyMMddhhmmss（14位）+ nodeId（机器id 1位）+ processId（进程id 4位）+ seq（5位）
	 * @return
	 */
	public String genClsAcctNo(AcctType acctType){
		String dateTimeStr = "";
		synchronized (BLOCK) {
			dateTimeStr = KC.date.format(new Date(), "yyyyMMddHHmmss");
			if(!StringUtils.equals(lastTimeStr, dateTimeStr)){
				seqHolder.set(0); // 秒数已不等 重置seq
				lastTimeStr = dateTimeStr;
			};
		}
		int seq = seqHolder.getAndIncrement();
		if(seq > 99999){
			logger.warn("生成billNo时，seq超限，必须增加billNo位数");
			seqHolder.set(0);
			seq = seqHolder.getAndIncrement();
		}
	
		StringBuilder sb = new StringBuilder(20);
		sb.append(acctType).append(dateTimeStr).append(this.cacheValue).append(fixedLeftString("" + seq, 5));
		return sb.toString();
	}
	
	/**
	 * 生成合同号
	 * 产品组简码（8） + yyyyMMddhhmmss（14位）+ ip(3位最后机器ip)+2位随机数+ seq（5位）
	 * @return
	 */
	public String genContrNo(String productGroupCd){
		String dateTimeStr = "";
		synchronized (BLOCK) {
			dateTimeStr = KC.date.format(new Date(), "yyyyMMddHHmmss");
			if(!StringUtils.equals(lastTimeStr, dateTimeStr)){
				seqHolder.set(0); // 秒数已不等 重置seq
				lastTimeStr = dateTimeStr;
			};
		}
		int seq = seqHolder.getAndIncrement();
		if(seq > 99999){
			logger.warn("生成ContrNo时，seq超限，必须增加ContrNo位数");
			seqHolder.set(0);
			seq = seqHolder.getAndIncrement();
		}
	
		StringBuilder sb = new StringBuilder(20);
		sb.append(fixedRightString(productGroupCd, 8)).append(dateTimeStr).append(this.cacheValue).append(fixedLeftString("" + seq, 5));
		logger.info("最终生成的contrNo={}", sb.toString());
		return sb.toString();
	}

	/**
	 * 生成合同号
	 * 产品组简码（8） + yyyyMMddhhmmss（14位）+ seq（10位）
	 * @return
	 */
	public String genContrNoV1(String productGroupCd){
		SeqData seqData = seqClient.getSeqData(CONTRACT_NO_SEQ);
		if(seqData.getValue() > 108000){
			throw new CjjServerException(500,"Seq out of range.");
		}

		String dateTimeStr = seqData.getDate().replace("-", "") + KC.date.format(new Date(), "HHmmss");
		StringBuilder sb = new StringBuilder();
		sb.append(fixedRightString(productGroupCd, 8)).append(dateTimeStr).append(fixedLeftString("" + seqData.getValue(), 10));
		return sb.toString();
	}
	/**
	 * 指定位数的随机数
	 * @param length
	 * @return
	 */
	public static String getRandString(int length) {
		String charList = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
		String rev = "";
		Random f = new Random();
		for (int i = 0; i < length; i++) {
			rev += charList.charAt(Math.abs(f.nextInt()) % charList.length());
		}
		return rev;
	}
//	public static void main(String[] args) {
//		final BillNoGenerate gen = new BillNoGenerate();
//		gen.nodeId = "F01";
//		gen.processId = "1A8";
//		gen.init();
//		final int threadCount = 1000;
//		final int addCount = 100;
//		final CountDownLatch latch = new CountDownLatch(threadCount);
//		final Map<String, AtomicInteger> map = new ConcurrentHashMap<>();
//		
//		long start = System.currentTimeMillis();
//		int i = threadCount;
//		while (i > 0) {
//			new Thread() {
//				@Override
//				public void run() {
//					int j = addCount;
//					while (j > 0) {
//						String billNo =  gen.genBillNo("mtxd");
//						AtomicInteger count = map.get(billNo);
//						if (count == null) {
//							map.put(billNo, new AtomicInteger(1));
//						} else {
//							count.getAndIncrement();
//						}
////						try {
////							Thread.sleep(RandomUtils.nextInt(0, 50));
////						} catch (InterruptedException e) {
////							e.printStackTrace();
////						}
//						j--;
//					}
//					latch.countDown();
//				}
//			}.start();
//			i--;
//		}
//		System.out.println("等待线程执行完成");
//		try {
//			latch.await();
//			System.out.println("线程执行完成,生成序号" + (threadCount*addCount) + "总耗时:" + (System.currentTimeMillis() -start ));
//		} catch (InterruptedException e) {
//			e.printStackTrace();
//		}
//		for (Entry<String, AtomicInteger> entry : map.entrySet()) {
//			System.out.println(entry);
//		}
//		
//	}
	
	/**
	 * 返回需要的长度的字符串
	 * 少则左填充0，多截后几位
	 * @param value
	 * @param bit
	 * @return
	 */
	protected String fixedLeftString(String value, int bit) {
		String padStr = StringUtils.leftPad(value, bit, DEFAULT_FIXED_CHARACTER);
		return StringUtils.substring(padStr, padStr.length() - bit);
	}

	/**
	 * 返回需要的长度的字符串
	 * 少则右填充0，多截后几位
	 * @param value
	 * @param bit
	 * @return
	 */
	protected String fixedRightString(String value, int bit) {
		String padStr = StringUtils.rightPad(value, bit, DEFAULT_FIXED_CHARACTER);
		return StringUtils.substring(padStr, padStr.length() - bit);
	}
	
	@PostConstruct
	public void init(){
//		this.nodeId = fixedLeftString(this.nodeId, 1);
//		this.processId = fixedLeftString(this.processId, 4);
		String lastIp = KC.ip.getInet4Address().split(SPILT)[3];
		String random = getRandString(2);
		this.cacheValue = fixedLeftString(lastIp, 3)+random;
		logger.info("初始化cacheValue,最后一段ip=[{}],2位随机数=[{}]", lastIp, random);
	}
}
