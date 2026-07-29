package cn.caijiajia.fundcore.util.substitutor;


import org.apache.commons.lang.text.StrSubstitutor;

import java.util.Map;

import static org.apache.commons.lang.text.StrSubstitutor.*;


/**
 * @author chenlong
 * @title: FormatStrSubstitutor
 * @date 2019-04-16 12:01
 */
public class FormatStrSubstitutor {

    public static String replaceFormat(final Object source, final Map valueMap) {
        String replace = new StrSubstitutor(new FormatStrLookup(valueMap), DEFAULT_PREFIX, DEFAULT_SUFFIX, DEFAULT_ESCAPE).replace(source);
        return replace;
    }
}
