package com.zzyl.nursing.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zzyl.common.exception.base.BaseException;
import com.zzyl.common.utils.CodeGenerator;
import com.zzyl.common.utils.DateUtils;
import com.zzyl.nursing.domain.*;
import com.zzyl.nursing.dto.CheckInApplyDto;
import com.zzyl.nursing.dto.CheckInConfigDto;
import com.zzyl.nursing.dto.CheckInElderDto;
import com.zzyl.nursing.mapper.*;
import com.zzyl.nursing.vo.CheckInConfigVo;
import com.zzyl.nursing.vo.CheckInDetailVo;
import com.zzyl.nursing.vo.CheckInElderVo;
import com.zzyl.nursing.vo.ElderFamilyVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.zzyl.nursing.service.ICheckInService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

/**
 * 入住Service业务层处理
 * 
 * @author alexis
 * @date 2026-12-25
 */
@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements ICheckInService
{
    @Autowired
    private CheckInMapper checkInMapper;
    @Autowired
    private ElderMapper elderMapper;
    @Autowired
    private BedMapper bedMapper;
    @Autowired
    private ContractMapper contractMapper;
    @Autowired
    private CheckInConfigMapper checkInConfigMapper;


    /**
     * 查询入住
     * 
     * @param id 入住主键
     * @return 入住
     */
    @Override
    public CheckIn selectCheckInById(Long id)
    {
        return getById(id);
    }

    /**
     * 查询入住列表
     * 
     * @param checkIn 入住
     * @return 入住
     */
    @Override
    public List<CheckIn> selectCheckInList(CheckIn checkIn)
    {
        return checkInMapper.selectCheckInList(checkIn);
    }

    /**
     * 新增入住
     * 
     * @param checkIn 入住
     * @return 结果
     */
    @Override
    public int insertCheckIn(CheckIn checkIn)
    {
        return save(checkIn) ? 1 : 0;
    }

    /**
     * 修改入住
     * 
     * @param checkIn 入住
     * @return 结果
     */
    @Override
    public int updateCheckIn(CheckIn checkIn)
    {
        return updateById(checkIn) ? 1 : 0;
    }

    /**
     * 批量删除入住
     * 
     * @param ids 需要删除的入住主键
     * @return 结果
     */
    @Override
    public int deleteCheckInByIds(Long[] ids)
    {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除入住信息
     * 
     * @param id 入住主键
     * @return 结果
     */
    @Override
    public int deleteCheckInById(Long id)
    {
        return removeById(id) ? 1 : 0;
    }

    /**
     * 申请入住
     *
     * @param dto 申请的入住对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyCheckIn(CheckInApplyDto dto) {

        //检验老人是否已入住若入住则抛出异常
        LambdaQueryWrapper<Elder> queryWrapper = new LambdaQueryWrapper<Elder>()
                .eq(Elder::getIdCardNo, dto.getCheckInElderDto().getIdCardNo())
                .in(Elder::getStatus,1,4);
        Elder elder = elderMapper.selectOne(queryWrapper);
        if(ObjectUtil.isNotEmpty(elder)){
            throw new BaseException("老人已入住");
        }

        //更新床位信息为已入住
        Bed bed = bedMapper.selectById(dto.getCheckInConfigDto().getBedId());
        bed.setBedStatus(1);
        bedMapper.updateById(bed);


        //新增或更新老人基本信息
        elder = insertOrUpdateElder(bed, dto.getCheckInElderDto());

        //新增合同编号
        String contractNumber ="HT"+ CodeGenerator.generateContractNumber();

        //新增签约办理
        insertContract(elder,contractNumber,dto);
        //新增入住信息
        CheckIn checkIn = insertCheckInInfo(elder, dto);

        //新增入住配置
        insertCheckInConfig(checkIn.getId(), dto.getCheckInConfigDto());
    }

    /**
     * 获取入住配置
     *
     * @param id 入住ID
     * @return 入住配置
     */
    @Override
    public CheckInDetailVo getCheckInDetail(Long id) {
        CheckIn checkIn = getById(id);
        CheckInDetailVo checkInDetailVo = new CheckInDetailVo();
        checkInDetailVo.setElderFamilyVoList(getElderFamilyVoList(checkIn));
        checkInDetailVo.setCheckInElderVo(getCheckInElderVo(checkIn));
        checkInDetailVo.setCheckInConfigVo(getCheckInConfigVo(checkIn));
        checkInDetailVo.setContract(getContract(checkIn));
        return checkInDetailVo;
    }

    /**
     * 查询家属信息列表
     *
     * @param checkIn 入住信息
     * @return 家属信息列表
     */
    private List<ElderFamilyVo> getElderFamilyVoList(CheckIn checkIn) {
        return JSON.parseArray(checkIn.getRemark(), ElderFamilyVo.class);
    }

    /**
     * 查询老人基本信息
     *
     * @param checkIn 入住信息
     * @return 老人信息
     */
    private CheckInElderVo getCheckInElderVo(CheckIn checkIn) {
        Elder elder = elderMapper.selectById(checkIn.getElderId());
        CheckInElderVo checkInElderVo = new CheckInElderVo();
        BeanUtils.copyProperties(elder, checkInElderVo);
        //计算年龄
        checkInElderVo.setAge(Period.between(LocalDate.parse(elder.getBirthday()), LocalDate.now()).getYears());
        return checkInElderVo;
    }

    /**
     * 查询入住配置
     *
     * @param checkIn 入住信息
     * @return 入住配置
     */
    private CheckInConfigVo getCheckInConfigVo(CheckIn checkIn) {
        CheckInConfig checkInConfig = checkInConfigMapper.selectOne(new LambdaQueryWrapper<CheckInConfig>()
                .eq(CheckInConfig::getCheckInId, checkIn.getId()));
        CheckInConfigVo checkInConfigVo = new CheckInConfigVo();
        BeanUtils.copyProperties(checkInConfig, checkInConfigVo);
        checkInConfigVo.setBedNumber(checkIn.getBedNumber());
        checkInConfigVo.setStartDate(checkIn.getStartDate());
        checkInConfigVo.setEndDate(checkIn.getEndDate());
        return checkInConfigVo;
    }

    /**
     * 查询签约办理
     *
     * @param checkIn 入住信息
     * @return 签约办理
     */
    private Contract getContract(CheckIn checkIn) {
        return contractMapper.selectOne(new LambdaQueryWrapper<Contract>()
                .eq(Contract::getElderId, checkIn.getElderId()));
    }

    /**
     * 新增入住配置
     * @param id 入住主键
     * @param checkInConfigDto 入住配置
     */
    private void insertCheckInConfig(Long id, CheckInConfigDto checkInConfigDto) {
        CheckInConfig checkInConfig=new CheckInConfig();
        BeanUtils.copyProperties(checkInConfigDto, checkInConfig);
        checkInConfig.setCheckInId(id);
        checkInConfigMapper.insert(checkInConfig);
    }

    /**
     * 新增入住信息
     * @param elder 老人
     * @param dto 申请的入住对象
     */
    private CheckIn insertCheckInInfo(Elder elder, CheckInApplyDto dto) {
        CheckIn checkIn=new CheckIn();
        checkIn.setElderId(elder.getId());
        checkIn.setElderName(elder.getName());
        checkIn.setIdCardNo(elder.getIdCardNo());
        checkIn.setStartDate(dto.getCheckInConfigDto().getStartDate());
        checkIn.setEndDate(dto.getCheckInConfigDto().getEndDate());
        checkIn.setNursingLevelName(dto.getCheckInConfigDto().getNursingLevelName());
        checkIn.setBedNumber(elder.getBedNumber());
        checkIn.setStatus(0);
        checkIn.setRemark(JSON.toJSONString(dto.getElderFamilyDtoList()));
        checkInMapper.insert(checkIn);
        return checkIn;
    }

    /**
     * 新增签约办理
     * @param elder 老人
     * @param contractNumber 合同编号
     * @param dto 申请的入住对象
     */
    private void insertContract(Elder elder, String contractNumber, CheckInApplyDto dto) {
        Contract contract=new Contract();
        BeanUtils.copyProperties(dto.getCheckInContractDto(), contract);
        contract.setContractNumber(contractNumber);
        contract.setElderId(elder.getId());
        contract.setElderName(elder.getName());

        //获取入住开始和结束时间
        LocalDateTime startDate = dto.getCheckInConfigDto().getStartDate();
        LocalDateTime endDate = dto.getCheckInConfigDto().getEndDate();
        contract.setStartDate(startDate);
        contract.setEndDate(endDate);
        //合同状态
        contract.setStatus(startDate.isAfter(LocalDateTime.now())?0:1);
        contractMapper.insert(contract);
    }

    /**
     * 新增或更新老人基本信息
     *
     * @param bed 床位
     * @param checkInElderDto 申请的入住对象
     */
    private Elder insertOrUpdateElder(Bed bed, CheckInElderDto checkInElderDto) {
        Elder elder=new Elder();
        BeanUtils.copyProperties(checkInElderDto, elder);
        elder.setBedId(bed.getId());
        elder.setBedNumber(bed.getBedNumber());
        elder.setStatus(1);
        //查旬老人信息
        LambdaQueryWrapper<Elder> queryWrapper = new LambdaQueryWrapper<Elder>()
                .eq(Elder::getIdCardNo, elder.getIdCardNo())
                .notIn(Elder::getStatus,1,4);
        Elder elderInDb = elderMapper.selectOne(queryWrapper);
        if(ObjectUtil.isNotEmpty(elderInDb)){
            elder.setId(elderInDb.getId());
            elderMapper.updateById(elder);
        }else{
            elderMapper.insert(elder);
        }
        return elder;
    }
}