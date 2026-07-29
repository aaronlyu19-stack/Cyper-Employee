package cn.sunline.cls.own.facility.loan;
//package cn.sunline.cls.own.facility.loan;
//
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//
//import org.junit.Test;
//
//import cn.sunline.cls.param.def.Product;
//import cn.sunline.cls.param.enums.CycleAdjType;
//import cn.sunline.cls.param.enums.CycleType;
//import cn.sunline.cls.param.enums.PmtDueDayType;
//import cn.sunline.cls.param.enums.RepayMethod;
//import cn.sunline.comm.KC;
//
//
//public class DateEvaluatorTest {
//
//	
//	@Test
//	public void test1() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.T;
//		product.cycleAdjValue = 3;
//		product.pmtDueDayType = PmtDueDayType.C;
////		product.pmtDueDayValue = 5;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-29");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, RepayMethod.AI, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, RepayMethod.AI, CycleType.M, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, RepayMethod.AI, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case1--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//
//	@Test
//	public void test2() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.S;
//		product.cycleAdjValue = 28;
//		product.pmtDueDayType = PmtDueDayType.C;
////		product.pmtDueDayValue = 5;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-29");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, RepayMethod.AI, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, product, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, RepayMethod.AI, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case2--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//	
//	@Test
//	public void test3() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.N;
//		product.cycleAdjValue = 1;
//		product.pmtDueDayType = PmtDueDayType.C;
////		product.pmtDueDayValue = 5;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-29");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, RepayMethod.AI, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, product, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, RepayMethod.AI, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case3--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//	
//	@Test
//	public void test4() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.D;
//		product.cycleAdjValue = 3;
//		product.pmtDueDayType = PmtDueDayType.C;
////		product.pmtDueDayValue = 5;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-29");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, RepayMethod.AI, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, product, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, RepayMethod.AI, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case4--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//	
//	@Test
//	public void test5() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.A;
//		product.cycleAdjValue = 3;
//		product.pmtDueDayType = PmtDueDayType.C;
////		product.pmtDueDayValue = 5;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-29");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, RepayMethod.AI, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, product, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case5--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//	
//	@Test
//	public void test6() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.T;
//		product.cycleAdjValue = 3;
////		product.pmtDueDayType = PmtDueDayType.D;
////		product.pmtDueDayValue = 1;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-28");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, product, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case6--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//	
//	@Test
//	public void test7() throws ParseException {
//		
//		Product product = new Product();
//		product.cycleAdjType = CycleAdjType.T;
//		product.cycleAdjValue = 3;
////		product.pmtDueDayType = PmtDueDayType.D;
////		product.pmtDueDayValue = 1;
//		product.ddDays = 1;
//		product.graceDays = 3;
//		
//		DateEvaluator loanDateEvaluator = new DateEvaluator();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		Date bizDate = sdf.parse("2015-10-28");
//		
//		Integer cycDay = loanDateEvaluator.getCycleDay(bizDate, product);
//		Date firstCycleDate = loanDateEvaluator.getFirstCycleDate(bizDate, product, 1);
//		Date expiredDate = loanDateEvaluator.getExpiredDate(firstCycleDate, 12, product, 1);
//		
//		Date nextCycleDate = loanDateEvaluator.getNextCycleDate(firstCycleDate, product, 1);
//		Date pmtDueDate = loanDateEvaluator.getPmtDueDate(nextCycleDate, product);
//		Date ddDate = loanDateEvaluator.getDdDate(pmtDueDate, product);
//		Date graceDate = loanDateEvaluator.getGraceDate(pmtDueDate, product);
//		
//		System.out.println("--------case7--------");
//		System.out.println("cycleAdj: " +KC.Enum.getInfo(CycleAdjType.class, product.cycleAdjType) +"|"+product.cycleAdjValue);
////		System.out.println("pmtDueDay: " +KC.Enum.getInfo(PmtDueDayType.class, product.pmtDueDayType) +"|"+product.pmtDueDayValue);
//		System.out.println("bizDate:" + sdf.format(bizDate));
//		System.out.println("cycleDay:" + cycDay);
//		System.out.println("firstCycleDate:" + sdf.format(firstCycleDate));
//		System.out.println("expiredDate:" + sdf.format(expiredDate));
//		System.out.println("nextCycleDate:" + sdf.format(nextCycleDate));
//		System.out.println("pmtDueDate:" + sdf.format(pmtDueDate));
//		System.out.println("ddDate:" + sdf.format(ddDate));
//		System.out.println("graceDate:" + sdf.format(graceDate));
//	}
//	
//}
