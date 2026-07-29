package cn.sunline.cls.own.facility.util;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import cn.sunline.common.exception.ProcessException;

public class ExcelOperate {

//	public static void main(String[] args) throws Exception {
//		File file = new File("H:\\work\\workspace_UI\\kylin-web-org-ui\\target\\classes\\users.xls");
//		Map<Integer,String[][]> datas = ExcelOperate.getData(file, 1);
//		for (String[][] arrays : datas.values()) {
//			for (String[] row : arrays) {
//				for (String cell : row) {
//					System.out.print(cell + ",");
//				}
//			}
//			System.out.println();
//		}
//	}

	public static Map<Integer,String[][]> getData(InputStream inputStream , int ignoreRows, String ext) throws FileNotFoundException, IOException {

		Map<Integer,String[][]> result = new LinkedHashMap<Integer,String[][]>();
		int rowSize = 0;
//		File file = new File(path);
		BufferedInputStream in = new BufferedInputStream(inputStream);
//		String[] nameAndExt = file.getName().split("\\.");
//		String ext = nameAndExt[nameAndExt.length - 1];

		// 打开Workbook
		Workbook wb = null;
		Cell cell = null;
		if ("xls".equals(ext)) {
		    wb = new HSSFWorkbook(in);
		} else if ("xlsx".equals(ext)) {
            wb = new XSSFWorkbook(in);
		} else {
		    throw new ProcessException("文件不是Excel文件格式。");
		}

		List<String[]> sheets = new ArrayList<String[]>();
		for (int sheetIndex = 0; sheetIndex <wb.getNumberOfSheets(); sheetIndex++) {
			Sheet st = wb.getSheetAt(sheetIndex);
			// 第一行为标题，不取
			for (int rowIndex = ignoreRows; rowIndex <= st.getLastRowNum(); rowIndex++) {
				Row row = st.getRow(rowIndex);
				if (row == null) {
					continue;
				}
				int tempRowSize = row.getLastCellNum() + 1;
				if (tempRowSize > rowSize) {
					rowSize = tempRowSize;
				}

				String[] values = new String[rowSize];
				Arrays.fill(values, "");
//				boolean hasValue = false;
				for (short columnIndex = 0; columnIndex <= row.getLastCellNum(); columnIndex++) {

					String value = "";
					cell = row.getCell(columnIndex);
					if (cell != null) {
						// 注意：一定要设成这个，否则可能会出现乱码
						// cell.setEncoding(HSSFCell.ENCODING_UTF_16);
						switch (cell.getCellType()) {
						case Cell.CELL_TYPE_STRING:
							value = cell.getStringCellValue();
							break;
						case Cell.CELL_TYPE_NUMERIC:
							if (DateUtil.isCellDateFormatted(cell)) {
								Date date = cell.getDateCellValue();
								if (date != null) {
									value = new SimpleDateFormat("yyyy-MM-dd").format(date);
								} else {
									value = "";
								}
							} else {
								value = new DecimalFormat("0").format(cell.getNumericCellValue());
							}
							break;
						case Cell.CELL_TYPE_FORMULA:
							// 导入时如果为公式生成的数据则无值
							if (!cell.getStringCellValue().equals("")) {
								value = cell.getStringCellValue();
							} else {
								value = cell.getNumericCellValue() + "";
							}
							break;
						case Cell.CELL_TYPE_BLANK:
							break;
						case Cell.CELL_TYPE_ERROR:
							value = "";
							break;
						case Cell.CELL_TYPE_BOOLEAN:
							value = (cell.getBooleanCellValue() == true ? "Y" : "N");
							break;
						default:
							value = "";
						}
					}
//					if (columnIndex == 0 && value.trim().equals("")) {
//						break;
//					}
					values[columnIndex] = rightTrim(value);
//					hasValue = true;
				}
//				if (hasValue) {
				sheets.add(values);
//				}
			}
			result.put(sheetIndex, sheets.toArray(new String[sheets.size()][]));
		}
		in.close();
		return result;
	}

	/**
	 * 读取Excel的内容，第一维数组存储的是一行中格列的值，二维数组存储的是多少个行
	 * 
	 * @param file
	 *            读取数据的源Excel
	 * @param ignoreRows
	 *            读取数据忽略的行数，比喻行头不需要读入 忽略的行数为1
	 * @return 读出的Excel中数据的内容
	 * @throws FileNotFoundException
	 * @throws IOException
	 */

	public static Map<Integer,String[][]> getData(File file, int ignoreRows) throws FileNotFoundException, IOException {
        String[] nameAndExt = file.getName().split("\\.");
        String ext = nameAndExt[nameAndExt.length - 1];
		return getData(new BufferedInputStream(new FileInputStream(file)), ignoreRows, ext);
	}

	/**
	 * 去掉字符串右边的空格
	 * 
	 * @param str
	 *            要处理的字符串
	 * @return 处理后的字符串
	 */
	public static String rightTrim(String str) {
		if (str == null) {
			return "";
		}
		int length = str.length();
		for (int i = length - 1; i >= 0; i--) {
			if (str.charAt(i) != 0x20) {
				break;
			}
			length--;
		}
		return str.substring(0, length);
	}
}