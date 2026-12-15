package com.titanforge.gym.intelligence;
import java.util.*;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import com.titanforge.gym.exception.BusinessRuleException;

public final class CoachModels {
    private CoachModels(){}
    public enum Goal {GENERAL_FITNESS,STRENGTH,MUSCLE,ENDURANCE,MOBILITY}
    public enum Experience {BEGINNER,INTERMEDIATE}
    public enum Equipment {BODYWEIGHT,DUMBBELLS,BAND,BARBELL,LEG_PRESS,ROW_MACHINE,CHEST_PRESS}
    public enum Preference {LOW_IMPACT,NO_OVERHEAD,NO_FLOOR}
    public enum Style {BALANCED,STRENGTH,MUSCLE_BUILDING,ENDURANCE,BODYWEIGHT,MOBILITY,CONTROLLED_STRENGTH}
    public enum Location {HOME,GYM}
    public enum Step {READY,ASK_DAYS,ASK_EQUIPMENT,ASK_DURATION}
    public record Profile(@NotNull Goal goal,@NotNull Experience experience,@Min(2) @Max(6)int days,@Min(15) @Max(90)int minutes,
        @NotNull @Size(min=1,max=7)Set<@NotNull Equipment> equipment,@NotNull @Size(max=3)Set<@NotNull Preference> preferences,@NotNull Style style,Location location){
        public static Profile defaults(){return new Profile(Goal.GENERAL_FITNESS,Experience.BEGINNER,2,30,Set.of(Equipment.BODYWEIGHT),Set.of(),Style.BALANCED,Location.HOME);}
        public Profile checked(){if(goal==null||experience==null||style==null||equipment==null||equipment.isEmpty()||equipment.size()>7||equipment.stream().anyMatch(Objects::isNull)||preferences==null||preferences.size()>3||preferences.stream().anyMatch(Objects::isNull)||days<2||days>6||!Set.of(15,20,30,45,60,75,90).contains(minutes))throw new BusinessRuleException(400,"Choose valid training preferences, 2–6 days and a supported workout duration.");return new Profile(goal,experience,days,minutes,Set.copyOf(equipment),Set.copyOf(preferences),style==Style.CONTROLLED_STRENGTH?Style.STRENGTH:style,location==null?Location.HOME:location);}
        public Profile goal(Goal g){Style s=g==Goal.STRENGTH?Style.STRENGTH:g==Goal.MUSCLE?Style.MUSCLE_BUILDING:g==Goal.ENDURANCE?Style.ENDURANCE:g==Goal.MOBILITY?Style.MOBILITY:Style.BALANCED;return new Profile(g,experience,days,minutes,equipment,preferences,s,location);}
        public Profile days(int d){return new Profile(goal,experience,d,minutes,equipment,preferences,style,location).checked();}
        public Profile minutes(int m){return new Profile(goal,experience,days,m,equipment,preferences,style,location).checked();}
        public Profile beginner(){return new Profile(goal,Experience.BEGINNER,days,minutes,equipment,preferences,style,location);}
        public Profile gear(Set<Equipment> e,Location l){return new Profile(goal,experience,days,minutes,e,preferences,style,l).checked();}
        public String canonical(){return goal+"|"+experience+"|"+days+"|"+minutes+"|"+style+"|"+location+"|"+equipment.stream().map(Enum::name).sorted().toList()+"|"+preferences.stream().map(Enum::name).sorted().toList();}
    }
    public record Conversation(Step step,@Min(0) @Max(20)int turn,@Min(0) @Max(1)int variation,boolean hasPlan){public static Conversation initial(){return new Conversation(Step.READY,0,0,false);}public Conversation checked(){if(step==null||turn<0||turn>20||variation<0||variation>1)throw new BusinessRuleException(400,"Start a new conversation to reset its state.");return this;}public Conversation next(Step s,int v,boolean plan){return new Conversation(s,Math.min(20,turn+1),v,plan);}}
    public record Request(@NotBlank @Size(max=1000)String message,@Valid Profile profile,@Valid Conversation conversation){}
    public record Exercise(String id,String name,int sets,String reps,int restSeconds,String equipment,String cue,String setup,String mistakes,String tempo){}
    public record Day(String label,String focus,int approximateMinutes,boolean restDay,int warmupMinutes,int easyMovementMinutes,int cooldownMinutes,List<Exercise> exercises){}
    public record Plan(String title,String source,String split,String version,List<Day> days,String warmup,String recovery,String progression,String equipmentNote,String durationNote){}
    public record Reply(String source,String status,String message,Plan plan,String notice,Profile profile,Conversation conversation,List<String> suggestions){}
    public record Availability(boolean enabled,String mode,String version){}
    public record Configuration(boolean enabled,String mode,int maxInputChars,boolean persistenceAvailable,int maxSavedPlans,String privacy){}
    public record ProfileSave(@NotNull @Valid Profile profile,boolean remember){}
    public record PlanSave(@NotBlank @Size(max=80)String name,@NotNull @Valid Profile profile,@Min(0) @Max(1)int variation){}
    public record Rename(@NotBlank @Size(max=80)String name){}
    public record Checklist(@NotNull @Size(max=120)Set<@NotBlank @Size(max=80)String> completedKeys){}
}
