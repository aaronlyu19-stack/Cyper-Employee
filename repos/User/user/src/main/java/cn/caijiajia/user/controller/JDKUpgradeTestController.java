package cn.caijiajia.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * JDK 升级测试Controller
 */
@RestController
@RequestMapping("/JDKUpgrade")
public class JDKUpgradeTestController {

	/**
	 * 测试文本块
	 *
	 * @return 测试
	 */
	@GetMapping("/testTextBlock")
	public String test() {
		return """
                JDK 17 run success.""";
	}

}