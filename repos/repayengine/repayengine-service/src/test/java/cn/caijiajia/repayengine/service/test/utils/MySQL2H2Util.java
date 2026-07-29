package cn.caijiajia.repayengine.service.test.utils;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/3/3 14:18
 **/

import com.google.common.base.Charsets;
import com.google.common.io.Files;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 转换navicat导出的mysql的建表语句为h2的语法
 * <p>
 * 主要的要注意的点是:
 * <p>
 * 1.设置H2为mysql模式, 能够经过 SET MODE MYSQL;语句来实现
 * <p>
 * 2.'`'所有要去掉
 * <p>
 * 3.字段的字符集设置'COLLATE utf8_bin'不支持, 须要删除, 如这样的'`operator` varchar(10) COLLATE utf8_bin NOT NULL'
 * <p>
 * 4.注释按道理也没问题的, 可是没有用, 因此删除了.
 * <p>
 * 5.'ENGINE=InnoDB'设置不支持, 删掉
 * <p>
 * 6.'DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP'不支持, 修改成H2相似的'AS CURRENT_TIMESTAMP'
 * <p>
 * 7.H2的索引名必需要全局惟一, 因此须要替换全部的索引名为全局惟一
 *
 * @author tudesheng
 * @since 2016年6月20日 下午8:37:52
 */
public class MySQL2H2Util {

    public static void main(String[] args) throws Exception {
        File file = new File("/Users/lujie/Desktop/repayengine.sql");
        String content = Files.toString(file, Charsets.UTF_8);

        content = "SET MODE MYSQL;\n\n" + content;

        content = content.replaceAll("`", "");
        content = content.replaceAll("COLLATE.*(?=D)", "");
        content = content.replaceAll("COMMENT.*'(?=,)", "");
        content = content.replaceAll("\\).*ENGINE.*(?=;)", ")");
        content = content.replaceAll("DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP", " AS CURRENT_TIMESTAMP");

        content = uniqueKey(content);

        System.out.println(content);
    }

    /**
     * h2的索引名必须全局惟一
     *
     * @param content sql建表脚本
     * @return 替换索引名为全局惟一
     */
    private static String uniqueKey(String content) {
        int inc = 0;
        Pattern pattern = Pattern.compile("(?<=KEY )(.*?)(?= \\()");
        Matcher matcher = pattern.matcher(content);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, matcher.group() + inc++);
        }
        matcher.appendTail(sb);
        content = sb.toString();
        return content;
    }

}