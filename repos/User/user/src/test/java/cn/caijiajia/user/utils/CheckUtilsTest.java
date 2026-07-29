package cn.caijiajia.user.utils;

import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.utils.doubleWriter.CheckUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * CheckUtilsTest
 */
@RunWith(MockitoJUnitRunner.class)
public class CheckUtilsTest {

	/**
	 * listStringCheck
	 */
	@Test
	public void listStringCheck() {
		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck1", null, null);
		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck2", new ArrayList<>(), null);
		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck3", Arrays.asList("1"), null);
		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck4", Arrays.asList("1"), new ArrayList<>());

		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck5", null, new ArrayList<>());
		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck6", null, Arrays.asList("1"));
		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck7", new ArrayList<>(), Arrays.asList("1"));

		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck8",Arrays.asList("2"), Arrays.asList("1"));

		CheckUtils.listStringCheck("CheckUtilsTest.listStringCheck9",Arrays.asList("2"), Arrays.asList("1","2"));
	}

	/**
	 * objectFieldCheck
	 */
	@Test
	public void objectFieldCheck(){

		User user = new User();
		user.setUid("uid1");
		User user2 = new User();
		user2.setUid("uid1");
		CheckUtils.objectFieldCheck("CheckUtilsTest.objectFieldCheck1",user,user2,Arrays.asList("uid"));

	}


	/**
	 * listCheck
	 */
	@Test
	public void listCheck(){

		User user = new User();
		user.setUid("uid2");
		User user2 = new User();
		user2.setUid("uid1");
		List<User> list1 = new ArrayList<>();
		list1.add(user);
		list1.add(user2);


		User user3 = new User();
		user3.setUid("uid1");
		User user4 = new User();
		user4.setUid("uid2");
		List<User> list2 = new ArrayList<>();
		list2.add(user3);
		list2.add(user4);

		CheckUtils.listCheck("CheckUtilsTest.objectFieldCheck1",list1,list2,"uid",Arrays.asList("uid"));

	}
}
