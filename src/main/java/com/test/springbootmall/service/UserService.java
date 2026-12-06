package com.test.springbootmall.service;

import com.test.springbootmall.dto.MemberResponse;
import com.test.springbootmall.dto.UserDto;
import com.test.springbootmall.model.Purchase;
import com.test.springbootmall.model.User;
import com.test.springbootmall.model.UserForHibernate;
import com.test.springbootmall.util.ErrorMassage;
import com.test.springbootmall.util.MyOrderPage;
import org.springframework.web.bind.annotation.PathVariable;

public interface UserService {
     MemberResponse registerMember(String userName, String phoneNumber, String password);
     MemberResponse renameMember(int userId, String userName);
     void deleteMember(int userId);
     ErrorMassage DoLogin(UserDto UserDto);
     User getUserData(UserDto UserDto);
     MyOrderPage<Purchase> getMemberOrders( String userId);
     UserForHibernate getUserDataByHibernate(UserDto UserDto);
}
