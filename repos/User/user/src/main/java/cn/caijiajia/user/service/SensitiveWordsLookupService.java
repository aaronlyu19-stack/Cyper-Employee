/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.service;

import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.constants.CommonConstants;
import cn.caijiajia.user.mapper.SensitiveNicknameMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
  
/**
 * 词语查找
 * @author Elliott
 *
 */
@Service
@Slf4j
public class SensitiveWordsLookupService implements ApplicationListener<ContextRefreshedEvent> {
	
	@Autowired
	private Configs configs;
	
	@Autowired
	private SensitiveNicknameMapper sensitiveNicknameMapper;
  
    @SuppressWarnings("rawtypes")
	private static Map[] sensitiveWordsList = null;
    private static Map<String, Integer> sensitiveWordIndex = new HashMap<String, Integer>();

  
    /**
    * 检查是否包含敏感词
    * @param content
    * @return
    */
    public boolean isSensitiveWordContained(String content) {
        boolean contained = false;
        
        for (int i = 0; i < content.length(); i++) {
            Integer index = sensitiveWordIndex.get(content.substring(i, i + 1));
            int p = 0;
  
            while ((index != null) && (index > 0)) {
                p++;
                index = index >> 1;
  
                String sub = "";
  
                if ((i + p) < content.length()) {
                    sub = content.substring(i, i + p);
                } else {
                    sub = content.substring(i);
                }
  
                if (((index % 2) == 1) && sensitiveWordsList[p].containsKey(sub)) {
                    contained = true;
                    break;
                }
            }
            
            if (contained) {
            	break;
            }
        }
  
        return contained;
    }

	/* (non-Javadoc)
	 * @see org.springframework.context.ApplicationListener#onApplicationEvent(org.springframework.context.ApplicationEvent)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void onApplicationEvent(ContextRefreshedEvent event) {
	    try {
            sensitiveWordsList = new Map[configs.getSensitiveWordsMaxLength()];
        }catch (Exception e){
	        log.info("项目启动暂无法加载配置项取默认值25");
            sensitiveWordsList = new Map[CommonConstants.USER_SENSITIVE_WORDS_MAX_LENGTH];
        }
        for (int i = 0; i < sensitiveWordsList.length; i++) {
        	sensitiveWordsList[i] = new HashMap<String, String>();
        }

        List<String> words = sensitiveNicknameMapper.getWords();

        for (String w : words) {
            if (StringUtils.isNotBlank(w)) {
            	sensitiveWordsList[w.length()].put(w.toLowerCase(), "");
                Integer index = sensitiveWordIndex.get(w.substring(0, 1));

                //生成索引，存入map
                if (index == null) {
                    index = 0;
                }

                int x = (int) Math.pow(2, w.length());
                index = (index | x);
                sensitiveWordIndex.put(w.substring(0, 1), index);
            }
        }
	}
}
