//package cn.sunline.cls.own.batch.export.s4000;
//
//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileNotFoundException;
//import java.io.FileReader;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Date;
//
//import org.springframework.batch.item.ItemProcessor;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//
//import cn.sunline.batch.task.reader.file.struct.LineItem;
//import cn.sunline.cls.base.facility.fmp.FmpCodeUtil;
//import cn.sunline.cls.base.facility.manager.TermManager;
//import cn.sunline.cls.infrastructure.shared.model.ClsCustInfo;
//import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
//import cn.sunline.cls.own.batch.context.Cls2FmpItemInfo;
//import cn.sunline.common.KC;
//import cn.sunline.ppy.dictionary.exchange.fmp.AccountActv;
//
//
//public class P4003MakeAccountActv implements ItemProcessor<LineItem<Cls2FmpItemInfo>, LineItem<Cls2FmpItemInfo>> {
//
//	@Value("#{env[fmpDatePartten]?:'yyyyMMdd'}")
//	private String fmpDatePartten;
//
//	@Value("#{env[fmpTimePartten]?:'HHmmss'}")
//	private String fmpTimePartten;
//	@Autowired
//	private TermManager termManager;
//
//	@Override
//	public LineItem<Cls2FmpItemInfo> process(LineItem<Cls2FmpItemInfo> line) throws Exception {
//		Cls2FmpItemInfo info =line.getLineObject();
//		if (KC.date.truncatedDateCompareTo(info.getLoan().getSetupDate(), info.getProcessDate()) != 0){
//			return line;
//		}
//
//		ClsLoan loan = info.getLoan();
//		ClsCustInfo custInfo = info.getCustInfo();
//
//		ArrayList<AccountActv> accountActvs = new ArrayList<>();
//
//		info.setwAccountActvs(accountActvs);
//		return line;
//	}
//
//	private AccountActv makeAccountActv(Cls2FmpItemInfo info, ClsCustInfo custInfo, ClsLoan loan, String acctInd){
//		AccountActv accountActv = new AccountActv();
//
//		/**  业务日期  */
//		accountActv.setBizDate(formatDate(info.getProcessDate()));
//		/**  流水号  */
////		accountActv.setSerialNo();//TODO
//		/**  借据号  */
//		accountActv.setLoanNo(loan.getBillNo());
//		/**  证件类型  */
//		accountActv.setCertType(FmpCodeUtil.toFmpCertType(custInfo.getCertType()));
//		/**  证件号  */
//		accountActv.setCertId(custInfo.getCertNo());
//		/**  账户类型  */
//		accountActv.setAccountIndicator(acctInd);
//		/**  银行卡号  */
////		accountActv.setAccountNo(card.getCardNo());
//		/**  银行名称  */
////		accountActv.setAccountName(card.getBankName());
//		/**  手机号  */
////		accountActv.setMoble(card.getMobile());
//		accountActv.setAcctingMode(loan.getAcctingMode().name());
//		return accountActv;
//	}
//
//	private String formatDate(Date date){
//		if (date==null) return null;
//		return KC.date.format(date, fmpDatePartten);
//	}
//
//	public static void main(String[] args) {
//		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(new File("C:\\Users\\lang\\Desktop\\test.txt")))) {
//			String line = null;
//			while ((line = bufferedReader.readLine())!=null){
//				String[] split = line.split("\t");
//				System.out.println("\t/**  "+split[1]+"  */");
//				System.out.println("\taccountActv.set"+split[0].substring(0,1).toUpperCase()+split[0].substring(1)+"();");
//			}
//		} catch (FileNotFoundException e) {
//			e.printStackTrace();
//		} catch (IOException e) {
//			e.printStackTrace();
//		}
//	}
//
//}
