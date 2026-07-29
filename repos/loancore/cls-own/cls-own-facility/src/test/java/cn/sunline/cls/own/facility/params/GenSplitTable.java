///**
// *
// */
//package cn.sunline.cls.own.facility.params;
//
//import java.math.BigDecimal;
//
//import cn.sunline.cls.own.facility.tool.GenSQL;
//import cn.sunline.cls.param.def.SplitTable;
//import cn.sunline.cls.param.enums.SplitSort;
//
///**
// * 金额拆分
// * @author pengjingbei
// */
//public class GenSplitTable {
//	private static final String ORG = "000000000001";
//	public static void main(String[] args) {
//
//		genSQL("001","按比例拆分",BigDecimal.valueOf(0.5),BigDecimal.valueOf(0),SplitSort.A);
//	}
//
//	private static void genSQL(String splitTableCd,String description,BigDecimal splitRate,BigDecimal splitAmt,SplitSort splitSort){
//		SplitTable s = new SplitTable();
//		s.splitTableCd = splitTableCd;
//		s.description = description;
//		s.splitMinAmt = BigDecimal.valueOf(25);
//		s.splitRate = splitRate;
//		s.splitAmt = splitAmt;
//		s.splitSort = splitSort;
//
//
//		GenSQL.printInsertSQL(999000801, ORG, splitTableCd, s.description, s);
//	}
//}
