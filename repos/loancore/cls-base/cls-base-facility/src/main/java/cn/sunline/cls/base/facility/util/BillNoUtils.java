package cn.sunline.cls.base.facility.util;

import cn.sunline.common.KC;
import org.apache.commons.lang3.StringUtils;

import java.text.MessageFormat;
import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

public class BillNoUtils extends SimpleUUIDUtils {
	public static final BillNoUtils DEFAULT = new BillNoUtils();

	/**
	 * 单机环境 billNo生成
	 *
	 * @return
	 */
	public String genUUIDNoIP() {
		return new StringBuilder(32).append(KC.date.format(new Date(), KC.datetimePattern.DATE)).append(format(getJVM())).append(format(getHiTime()))
				.append(format(getLoTime())).append(format(getCount())).toString();
	}


	/**
	 * 生成借据号 规则: yyyyMMdd + time的后8位 + 4位随机数
	 *
	 * @return
	 */
	public static String genBillNo() {
		return BillNoUtils.DEFAULT.genUUIDNoIP();
	}

	public static void main(final String[] args) {
		Map<String, Integer> map = new ConcurrentHashMap<>();
		int threadNum = 200;
		CountDownLatch countDownLatch = new CountDownLatch(threadNum);
		long start = System.currentTimeMillis();
		for (int i = 0; i < threadNum; i++) {
			new ThreadTest(countDownLatch, map).start();
		}
		try {
			countDownLatch.await();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		System.out.println("主线程输出总记录条数:" + map.size() + "++++++++++++++++++");
		System.out.println("生成耗时:" + (System.currentTimeMillis() - start));
		System.out.println("主线程输出重复结果------------------");
		for (Entry<String, Integer> entry : map.entrySet()) {
			if (entry.getValue() > 1) {
				System.out.println(entry.getKey() + ":" + entry.getValue());
			}
		}
	}

}


class ThreadTest extends Thread {
	private Map<String, Integer> map;
	private CountDownLatch countDownLatch;

	public ThreadTest(CountDownLatch countDownLatch, Map<String, Integer> map) {
		this.map = map;
		this.countDownLatch = countDownLatch;
	}

	@Override
	public void run() {
		String pattern = "线程[{0}]第[{1}]次生成[{2}]";
		for (int i = 0; i < 1000; i++) {
			String str = BillNoUtils.genBillNo();
			System.out.println(MessageFormat.format(pattern, StringUtils.leftPad(Thread.currentThread().getName(), 9),
					StringUtils.leftPad(i + "", 4), str));
			if (map.keySet().contains(str)) {
				map.put(str, map.get(str) + 1);
			} else {
				map.put(str, 1);
			}
		}
		countDownLatch.countDown();
	}
}
