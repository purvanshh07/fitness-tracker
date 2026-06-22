package com.project.fitness.services;
import com.project.fitness.dto.ActivityRequest;
import com.project.fitness.dto.ActivityResponse;
import com.project.fitness.model.Activity;
import com.project.fitness.model.ActivityType;
import com.project.fitness.model.User;
import com.project.fitness.repository.ActivityRepository;
import com.project.fitness.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    public ActivityResponse saveActivity(ActivityRequest activityRequest) {
      User user = userRepository.findById(activityRequest.getUserId())
              .orElseThrow(() -> new RuntimeException("Invalid user: " + activityRequest.getUserId()));
       Activity activity = Activity.builder()
               .user(user)
               .type(activityRequest.getType())
               .duration(activityRequest.getDuration())
               .caloriesBurned(activityRequest.getCaloriesBurned())
               .startTime(activityRequest.getStartTime())
               .additionalMetrics(activityRequest.getAdditionalMetrics())
               .build();
       Activity savedActivity =  activityRepository.save(activity);

       return maptoResponse(savedActivity);
    }

    private ActivityResponse maptoResponse(Activity savedActivity) {
        ActivityResponse response = new ActivityResponse();
        response.setId(savedActivity.getId());
        response.setUserId(savedActivity.getUser().getId());
        response.setType(savedActivity.getType());
        response.setAdditionalMetrics(savedActivity.getAdditionalMetrics());
        response.setCaloriesBurned(savedActivity.getCaloriesBurned());
        response.setDuration(savedActivity.getDuration());
        response.setCreatedAt(savedActivity.getCreatedAt());
        response.setUpdatedAt(savedActivity.getUpdatedAt());
        return response;
    }

    public List<ActivityResponse> getUserActivities(String userId) {
        List <Activity> activityList = activityRepository.findAllByUserId(userId);
        return activityList.stream().map(this::maptoResponse)
                .collect(Collectors.toList())
                ;

    }
}
