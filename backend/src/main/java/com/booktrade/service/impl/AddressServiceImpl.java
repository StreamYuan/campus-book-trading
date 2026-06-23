package com.booktrade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.booktrade.entity.Address;
import com.booktrade.mapper.AddressMapper;
import com.booktrade.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 地址服务实现
 */
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressMapper addressMapper;

    @Override
    public List<Address> listByUser(Long userId) {
        return addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getCreateTime));
    }

    @Override
    @Transactional
    public void add(Long userId, Address address) {
        address.setUserId(userId);
        address.setCreateTime(LocalDateTime.now());

        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(userId);
        }

        addressMapper.insert(address);
    }

    @Override
    @Transactional
    public void update(Long userId, Address address) {
        var exist = addressMapper.selectById(address.getId());
        if (exist == null || !exist.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }

        // 如果设置为默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(userId);
        }

        address.setUserId(userId);
        addressMapper.updateById(address);
    }

    @Override
    public void delete(Long userId, Long addressId) {
        var exist = addressMapper.selectById(addressId);
        if (exist == null || !exist.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }
        addressMapper.deleteById(addressId);
    }

    /**
     * 清除用户的默认地址
     */
    private void clearDefault(Long userId) {
        var defaultAddresses = addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .eq(Address::getIsDefault, 1));
        for (var addr : defaultAddresses) {
            addr.setIsDefault(0);
            addressMapper.updateById(addr);
        }
    }
}