package cn.caijiajia.channelcore.utils;

import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.text.DecimalFormat;

public class MoneyParser implements ObjectDeserializer , ObjectSerializer {

    public static final DecimalFormat percentFormat = new DecimalFormat("0.00");

    @Override
    public <T> T deserialze(DefaultJSONParser defaultJSONParser, Type type, Object o) {
        String val = defaultJSONParser.getLexer().stringVal();
        if (StringUtils.isBlank(val)) {
            return (T) Integer.valueOf(0);
        }
        BigDecimal bigDecimal;
        try {
            bigDecimal = BigDecimal.valueOf(defaultJSONParser.getLexer().floatValue());
        } catch (NumberFormatException e) {
            bigDecimal = new BigDecimal(defaultJSONParser.getLexer().stringVal());
        }
        int intValue = bigDecimal.multiply(BigDecimal.valueOf(100)).intValue();
        return (T) Integer.valueOf(intValue);
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }

    @Override
    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        SerializeWriter serializeWriter = serializer.out;
        if (object == null) {
            serializeWriter.writeString("0.00");
            return;
        }
        Number intValue = (Number) object;
        double doubleValue = NumberUtil.divide(intValue, Integer.valueOf(100)).doubleValue();
        String format_both = MoneyParser.format(doubleValue); //保留两位小数
        serializeWriter.writeString(format_both);
    }

    public static String format (Object val) {
        DecimalFormat decimalFormat = new DecimalFormat("0.00");
        return decimalFormat.format(val);
    }
}
