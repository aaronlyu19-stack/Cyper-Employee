package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.service.hierarchy.HierarchyTradeLogService;
import cn.caijiajia.accountingoperation.service.hierarchy.repository.HierarchyRepository;
import cn.caijiajia.tradecommon.tradelog.bo.log.TradeLog;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-11-03
 * Time: 5:09 下午
 * @author liuxinkai
 */
@Component
public class HierarchyOderParsingUtil {

    public static String acceptParseCharacters(String hierarchyRepaymentOrder){
        String[] split = hierarchyRepaymentOrder.split(",");
        String s = acceptParseCharactersUtil(split);
        return s;
    }
    public static String acceptParseCharactersUtil(String... query) {
        String ParseCharacters = "";
        for (String s : query) {
            if(s.equals("本金")){
                ParseCharacters+="PRINCIPAL,";
            }
            if(s.equals("利息")){
                ParseCharacters+="INTEREST,";
            }
            if(s.equals("担保费")){
                ParseCharacters+="GUARANTEE_FEE,";
            }
            if(s.equals("提前结清手续费")){
                ParseCharacters+="ADV_SETTLE_FEE,";
            }
            if(s.equals("违约金")){
                ParseCharacters+="LATE_FEE,";
            }
            if(s.equals("罚息")){
                ParseCharacters+="PENALTY,";
            }

        }
        ParseCharacters = ParseCharacters.substring(0, ParseCharacters.lastIndexOf(","));
        return ParseCharacters;
    }


    public static String sendParseCharacters(String hierarchyRepaymentOrder){
        String[] split = hierarchyRepaymentOrder.split(",");
        String s = sendParseCharactersUtil(split);
        return s;
    }
    public static String sendParseCharactersUtil(String... query) {
        String ParseCharacters = "";
        for (String s : query) {
            if(s.equals("PRINCIPAL")){
                ParseCharacters+="本金,";
            }
            if(s.equals("INTEREST")){
                ParseCharacters+="利息,";
            }
            if(s.equals("GUARANTEE_FEE")){
                ParseCharacters+="担保费,";
            }
            if(s.equals("ADV_SETTLE_FEE")){
                ParseCharacters+="提前结清手续费,";
            }
            if(s.equals("LATE_FEE")){
                ParseCharacters+="违约金,";
            }
            if(s.equals("PENALTY")){
                ParseCharacters+="罚息,";
            }

        }
        ParseCharacters = ParseCharacters.substring(0, ParseCharacters.lastIndexOf(","));
        return ParseCharacters;
    }


    public static String sendParseCharactersentryOrdersCaption(String hierarchyRepaymentOrder){
        String[] split = hierarchyRepaymentOrder.split(",");
        String s = sendParseCharactersentryOrdersCaptionUtil(split);
        return s;
    }
    public static String sendParseCharactersentryOrdersCaptionUtil(String... query) {
        String ParseCharacters = "";
        for (String s : query) {
            if(s.equals("PRINCIPAL")){
                ParseCharacters+="本金|";
            }
            if(s.equals("INTEREST")){
                ParseCharacters+="利息|";
            }
            if(s.equals("GUARANTEE_FEE")){
                ParseCharacters+="担保费|";
            }
            if(s.equals("ADV_SETTLE_FEE")){
                ParseCharacters+="提前结清手续费|";
            }
            if(s.equals("LATE_FEE")){
                ParseCharacters+="违约金|";
            }
            if(s.equals("PENALTY")){
                ParseCharacters+="罚息|";
            }

        }
        ParseCharacters = ParseCharacters.substring(0, ParseCharacters.lastIndexOf("|"));

        return ParseCharacters;
    }

}
