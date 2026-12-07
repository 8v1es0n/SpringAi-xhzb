package com.xhzb.nursing.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xhzb.common.constant.CacheConstants;
import com.xhzb.common.utils.StringUtils;
import com.xhzb.nursing.domain.DeviceData;
import com.xhzb.nursing.domain.Room;
import com.xhzb.nursing.domain.vo.BedVo;
import com.xhzb.nursing.domain.vo.DeviceVo;
import com.xhzb.nursing.mapper.DeviceDataMapper;
import com.xhzb.nursing.mapper.RoomMapper;
import com.xhzb.nursing.service.IDeviceDataService;
import com.xhzb.nursing.service.IRoomService;
import com.xhzb.nursing.domain.vo.RoomVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 房间Service业务层处理
 *
 * @author ruoyi
 * @date 2025-03-28
 */
@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements IRoomService {
    @Autowired
    private RoomMapper roomMapper;
    @Autowired
    private IDeviceDataService deviceDataService;

    /**
     * 查询房间
     *
     * @param id 房间主键
     * @return 房间
     */
    @Override
    public Room selectRoomById(Long id) {
        return getById(id);
    }

    /**
     * 查询房间列表
     *
     * @param room 房间
     * @return 房间
     */
    @Override
    public List<Room> selectRoomList(Room room) {
        return roomMapper.selectRoomList(room);
    }

    /**
     * 新增房间
     *
     * @param room 房间
     * @return 结果
     */
    @Override
    public int insertRoom(Room room) {
        return save(room) ? 1 : 0;
    }

    /**
     * 修改房间
     *
     * @param room 房间
     * @return 结果
     */
    @Override
    public int updateRoom(Room room) {
        return updateById(room) ? 1 : 0;
    }

    /**
     * 批量删除房间
     *
     * @param ids 需要删除的房间主键
     * @return 结果
     */
    @Override
    public int deleteRoomByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 根据楼层 id 获取房间视图对象列表
     *
     * @param floorId
     * @return
     */
    @Override
    public List<RoomVo> getRoomsByFloorId(Long floorId) {
        return roomMapper.selectByFloorId(floorId);
    }


    /**
     * 获取所有房间（负责老人）
     *
     * @param floorId
     * @return
     */
    @Override
    public List<RoomVo> getRoomsWithNurByFloorId(Long floorId) {
        return roomMapper.selectByFloorIdWithNur(floorId);
    }

    /**
     * 按照房间id查询楼层、房间、价格
     * @param id    房间id
     * @return  返回结果
     */
    @Override
    public RoomVo getRoomById(Long id) {
        return roomMapper.getRoomById(id);
    }

    /**
     * 获取指定楼层的房间及房间/床位绑定的智能设备与设备上报数据
     * 1、SQL查出楼层下的房间、房间设备、床位、床位入住老人、床位设备
     * 2、逐个设备从Redis填充最新上报数据
     * 3、过滤掉没有房间设备且床位也没有设备的房间
     *
     * @param floorId 楼层ID
     * @return 房间视图列表
     */
    @Override
    public List<RoomVo> getRoomsWithDeviceByFloorId(Long floorId) {
        List<RoomVo> rooms = roomMapper.selectRoomsWithDeviceByFloorId(floorId);
        if (rooms == null || rooms.isEmpty()) {
            return new ArrayList<>();
        }
        List<RoomVo> result = new ArrayList<>();
        for (RoomVo room : rooms) {
            // 填充房间设备数据，并判断房间是否有设备
            boolean hasRoomDevice = fillDeviceLastData(room.getDeviceVos());
            // 填充床位设备数据，并判断床位是否有设备
            boolean hasBedDevice = false;
            if (room.getBedVoList() != null) {
                for (BedVo bed : room.getBedVoList()) {
                    if (fillDeviceLastData(bed.getDeviceVos())) {
                        hasBedDevice = true;
                    }
                }
            }
            // 没有房间设备而且床位也没有设备的房间不展示
            if (hasRoomDevice || hasBedDevice) {
                result.add(room);
            }
        }
        return result;
    }

    /**
     * 从Redis为设备列表填充最新上报数据
     *
     * @param deviceVos 设备列表
     * @return 设备列表非空返回true，否则返回false
     */
    private boolean fillDeviceLastData(List<DeviceVo> deviceVos) {
        if (deviceVos == null || deviceVos.isEmpty()) {
            return false;
        }
        for (DeviceVo device : deviceVos) {
            device.setDeviceDataVos(deviceDataService.getDeviceLastData(device.getIotId()));
        }
        return true;
    }
}
