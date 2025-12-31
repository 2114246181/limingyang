package com.parking.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.parking.common.PageResult;
import com.parking.entity.ParkingSpace;
import com.parking.mapper.ParkingSpaceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ParkingSpaceService {
    private final ParkingSpaceMapper parkingSpaceMapper;

    public void create(ParkingSpace space) {
        space.setStatus(0);
        space.setAvailable(1);
        parkingSpaceMapper.insert(space);
    }

    public void update(ParkingSpace space) {
        parkingSpaceMapper.updateById(space);
    }

    public void delete(Long id) {
        parkingSpaceMapper.deleteById(id);
    }

    public ParkingSpace getById(Long id) {
        return parkingSpaceMapper.selectById(id);
    }

    public PageResult<ParkingSpace> pageByOwner(Long ownerId, Integer pageNum, Integer pageSize) {
        Page<ParkingSpace> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ParkingSpace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParkingSpace::getOwnerId, ownerId).orderByDesc(ParkingSpace::getCreateTime);
        Page<ParkingSpace> result = parkingSpaceMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public PageResult<ParkingSpace> search(String keyword, String location, Integer pageNum, Integer pageSize) {
        Page<ParkingSpace> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ParkingSpace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParkingSpace::getStatus, 1).eq(ParkingSpace::getAvailable, 1);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(ParkingSpace::getSpaceName, keyword).or().like(ParkingSpace::getAddress, keyword));
        }
        wrapper.orderByDesc(ParkingSpace::getCreateTime);
        Page<ParkingSpace> result = parkingSpaceMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public PageResult<ParkingSpace> pageForAdmin(Integer pageNum, Integer pageSize, Integer status) {
        Page<ParkingSpace> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ParkingSpace> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ParkingSpace::getStatus, status);
        }
        wrapper.orderByDesc(ParkingSpace::getCreateTime);
        Page<ParkingSpace> result = parkingSpaceMapper.selectPage(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords());
    }

    public void audit(Long id, Integer status, String reason) {
        ParkingSpace space = new ParkingSpace();
        space.setId(id);
        space.setStatus(status);
        parkingSpaceMapper.updateById(space);
    }

    public void updateAvailable(Long id, Integer available) {
        ParkingSpace space = new ParkingSpace();
        space.setId(id);
        space.setAvailable(available);
        parkingSpaceMapper.updateById(space);
    }
}
