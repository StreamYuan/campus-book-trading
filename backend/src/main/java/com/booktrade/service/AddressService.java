package com.booktrade.service;

import com.booktrade.entity.Address;
import java.util.List;

/**
 * 地址服务接口
 */
public interface AddressService {

    List<Address> listByUser(Long userId);

    void add(Long userId, Address address);

    void update(Long userId, Address address);

    void delete(Long userId, Long addressId);
}