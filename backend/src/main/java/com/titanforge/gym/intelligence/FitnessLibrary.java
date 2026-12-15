package com.titanforge.gym.intelligence;
import java.util.*;import org.springframework.stereotype.Component;import static com.titanforge.gym.intelligence.CoachModels.*;

@Component
public class FitnessLibrary {
    private final ExerciseCatalog catalog;public FitnessLibrary(ExerciseCatalog c){catalog=c;}
    public Plan plan(Profile raw){return plan(raw,0);}
    public Plan plan(Profile raw,int variation){
        Profile p=raw.checked();boolean mobility=p.style()==Style.MOBILITY||(p.style()==Style.BALANCED&&p.goal()==Goal.MOBILITY),endurance=p.style()==Style.ENDURANCE||(p.style()==Style.BALANCED&&p.goal()==Goal.ENDURANCE);
        boolean splitEligible=p.experience()==Experience.INTERMEDIATE&&p.minutes()>=45&&p.style()!=Style.BODYWEIGHT&&!mobility&&!endurance&&(p.goal()==Goal.MUSCLE||p.goal()==Goal.STRENGTH)&&p.equipment().stream().anyMatch(e->e!=Equipment.BODYWEIGHT);
        String split=mobility?"Mobility and flexibility":endurance?"Endurance and movement":splitEligible&&p.days()>=5?"Push / pull / legs":splitEligible&&p.days()==4?"Upper / lower":"Full-body foundations";
        int[] slots=switch(p.days()){case 2->new int[]{0,3};case 3->new int[]{0,2,4};case 4->new int[]{0,1,3,4};case 5->new int[]{0,1,2,4,5};default->new int[]{0,1,2,4,5,6};};
        List<Day> days=new ArrayList<>();List<String> weekdays=List.of("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday");
        for(int day=0;day<7;day++){int n=-1;for(int i=0;i<slots.length;i++)if(slots[i]==day)n=i;if(n<0){days.add(new Day(weekdays.get(day),"Rest day",0,true,0,0,0,List.of()));continue;}
            boolean easy=!splitEligible&&!mobility&&!endurance&&!(p.days()==2||p.days()==3||(p.days()==4?(day==0||day==3):(day==0||day==2||day==4)));String focus=easy?"Easy movement and recovery":split.equals("Upper / lower")?(n%2==0?"Upper body":"Lower body"):split.equals("Push / pull / legs")?List.of("Push","Pull","Legs").get(n%3):split;
            List<String> patterns=mobility?List.of("MOBILITY","CORE","CALF"):endurance||easy?List.of("CARDIO","MOBILITY","CORE"):focus.equals("Upper body")?List.of("PUSH","PULL","ARMS","CORE"):focus.equals("Lower body")||focus.equals("Legs")?List.of("SQUAT","HINGE","CALF","CORE"):focus.equals("Push")?List.of("PUSH","ARMS","CORE"):focus.equals("Pull")?List.of("PULL","ARMS","CORE"):List.of("SQUAT","PUSH","PULL","HINGE","CORE","CALF");
            int warm=p.minutes()==15?3:p.minutes()>=45?8:5,cool=p.minutes()==15?2:p.minutes()>=45?5:3;
            int targetCount=p.minutes()<=20?3:p.minutes()==30?4:p.minutes()==45?5:6,sets=p.minutes()<=20?1:p.experience()==Experience.BEGINNER?2:3;
            if(p.preferences().contains(Preference.LOW_IMPACT))sets=Math.min(sets,2);if(mobility||endurance||easy)sets=1;int rest=p.style()==Style.STRENGTH||p.goal()==Goal.STRENGTH?120:p.style()==Style.MUSCLE_BUILDING||p.goal()==Goal.MUSCLE?90:60;
            if(p.preferences().contains(Preference.LOW_IMPACT))rest=Math.max(90,rest);
            List<ExerciseCatalog.Entry> selected=new ArrayList<>();for(String pattern:patterns){var choices=catalog.candidates(pattern,p);if(choices.isEmpty())continue;int selectedIndex=selected.isEmpty()&&variation==1&&choices.size()>1?1:0;var entry=choices.get(selectedIndex);if(selected.stream().noneMatch(e->e.id().equals(entry.id())))selected.add(entry);if((mobility||endurance)&&choices.size()>1&&selected.size()<targetCount)selected.add(choices.get(1));if(selected.size()>=targetCount)break;}
            int budget=(p.minutes()-warm-cool)*60;while(sets>1&&seconds(selected,sets,rest)>budget)sets--;while(selected.size()>1&&seconds(selected,sets,rest)>budget)selected.remove(selected.size()-1);
            int main=(int)Math.ceil(seconds(selected,sets,rest)/60.0),remaining=Math.max(0,p.minutes()-warm-cool-main);
            // Longer availability adds easy movement, never unlimited resistance volume.
            int easyMinutes=Math.min(remaining,p.experience()==Experience.BEGINNER?20:30);if(mobility)easyMinutes=Math.min(remaining,20);
            int duration=warm+cool+main+easyMinutes;
            List<Exercise> exercises=new ArrayList<>();for(var e:selected)exercises.add(new Exercise(e.id(),e.name(),sets,e.pattern().equals("CORE")?"6–10 each side":e.pattern().equals("CARDIO")?"2–3 comfortable minutes":e.pattern().equals("MOBILITY")?"5–8 gentle repetitions":p.style()==Style.STRENGTH||p.goal()==Goal.STRENGTH?"6–10":"8–12",e.pattern().equals("CARDIO")||e.pattern().equals("MOBILITY")?30:rest,e.gear()==Equipment.BODYWEIGHT?"Bodyweight":e.gear().name().replace('_',' '),e.cue(),e.setup(),e.mistakes(),"Controlled; no bouncing or breath-holding"));
            days.add(new Day(weekdays.get(day),focus,duration,false,warm,easyMinutes,cool,List.copyOf(exercises)));
        }
        return new Plan((p.experience()==Experience.BEGINNER?"Beginner ":"")+split,"CURATED_TEMPLATE",split,"6B",List.copyOf(days),"Start with the listed minutes of easy walking or marching and comfortable practice repetitions.","Rest days are part of the weekly schedule. Keep activity comfortable, stop for significant pain or unusual symptoms and avoid doubling missed sessions.","Build repetitions gradually within the listed range. When control and recovery are consistent, consider a small resistance increase. Keep a few repetitions in reserve; maximum-effort tests and aggressive supersets are not needed.",(p.location()==Location.HOME?"Home training: check clear floor space and stable supports. ":"Gym training: ask staff to demonstrate equipment settings and check clear space. ")+"Only your selected equipment and stated bodyweight alternatives are used. Bodyweight style ignores other equipment. This does not verify a listed gym’s facilities.","Workout duration is the time available for one session. Estimates include warm-up, exercise/rest/transition time, optional easy movement and cooldown. Longer beginner availability may finish early rather than add excessive volume.");
    }
    private int seconds(List<ExerciseCatalog.Entry> entries,int sets,int rest){int total=0;for(var e:entries){int effort=e.pattern().equals("CARDIO")?180:e.pattern().equals("CORE")?60:e.pattern().equals("MOBILITY")?60:36;total+=sets*effort+Math.max(0,sets-1)*rest+45;}return total;}
    public String recovery(){return "Leave an easy or rest day between demanding sessions for the same muscle groups. Gentle walking is optional. Reduce the next session if recovery is incomplete and stop movements that cause pain.";}
    public String progression(){return "Use controlled repetitions and a comfortable load. Add a repetition before a small load increase, while keeping form steady and a few repetitions in reserve. Supersets are optional for experienced users; these starter plans use separate exercises with full rest to keep technique clear.";}
}
