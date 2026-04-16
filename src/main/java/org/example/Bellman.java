package org.example;
import java.util.*;

public class Bellman {

    private final float[] weights;
    private final int[]cost;
    private float currentWeight;
    private int[]x;
    private int F = 0;

    public void setValues(int id) { //change all cur values by id, final iter
        this.currentWeight = currentWeight - weights[id];
        this.F = F + cost[id];
        this.x[id]++;
    }
    public int calculateF(int id) {
        return F + cost[id];
    }
    public int calcFbyX(int []v){
        int s = 0;
        for (int i = 0;i<v.length;i++){
            s+=cost[i]*v[i];
        }
        return s;
    }
    public float calculateWeight(float weight, int id) {
        return weight - weights[id];
    }
    public float calculateWeightbyX(int[] v) {
        float takenWeight = 0;
        for (int i = 0; i< v.length;i++){
            takenWeight += v[i]*weights[i];
        }
        return takenWeight;
    }

    public Bellman(int[]cost, float[]weights, float bpWeight) {
        this.weights = weights;
        this.cost = cost;
        this.currentWeight = bpWeight;
        this.x = new int[weights.length];
        Arrays.fill(x,0);
    }



    private int [] fillX(int [] x,int id){ // добавить 1 к вектору решений
        x[id]++;
        return x;
    }
    private boolean isBackpackFull(float currentW, int id){ //проверка на полный рюкзак
        return currentW - weights[id] < 0;
    }

    private void iterate(float currentWeight, int currentF, int id,int[] x,Result cur){
        if (!isBackpackFull(currentWeight,id)){
            setValues(id);
            cur.setXF(this.x,this.F);
            System.out.println("Итерация: " + cur);
        }
        else {
            System.out.println("Работа завершена");
            System.out.println("Best: " + cur.toString());
        }
    }
    private String printVec(int[] vec){
        StringBuilder s = new StringBuilder("( ");
        for (int j : vec) {
            s.append(j).append(" ");
        }
        s.append(")");

        return (s + " ");
    }

    private Result iter(int[] startSol, Result bestResult) {
        HashMap<Float,  Result> map = new HashMap<>();

        for (float k = 0;k <= this.currentWeight;k = k + 0.25f){
            map.put(k, new Result(new int[]{0,0,0},0));
        }

        for (int i = 0; i < startSol.length;i++){
            map.put(calculateWeightbyX(startSol),new Result(startSol,calcFbyX(startSol)));
        }
        float opt = 0;
        int bestF = 0;


        System.out.println("Start: ");
        float startWeight = calculateWeightbyX(startSol); //посчитаем вес начальный
        for (float i = startWeight;i <= this.currentWeight;i = i + 0.25f) {
            for (int j = 0; j < startSol.length; j++) {
                if (j == 1) continue;  // пропускаем аптечку
                if ((i + weights[j] <= this.currentWeight)){
                    if (map.get(i).getF() + cost[j] > map.get(i + weights[j]).getF()){
                        int[] newX = map.get(i).getX().clone();
                        newX[j]++;
                        map.put(i + weights[j],new Result(newX,map.get(i).getF() + cost[j]));
                    }
                }
            }
            if (map.get(i).getF() > bestF)
            {
                bestF = map.get(i).getF();
                opt = i;
            }
            System.out.println(map.get(i));
        }
        System.out.println("Оптимальное решение для начального решения: " + printVec(startSol) + " " + map.get(opt));
        return map.get(opt); // изменить и переделать
    }

    public Result bellmanEq() {
        int []bestX = {1,1,1}; // взята 1 аптечка
        int []bestX_2 = {1,2,1}; //взяты 2 аптечки
        Result res,res1 = new Result();
        // взята 1 аптечка
        res = iter(bestX,new Result(bestX,calcFbyX(bestX)));
        // взяты 2 аптечки
        res1 = iter(bestX_2,new Result(bestX_2,calcFbyX(bestX_2)));
        if (res.getF() >= res1.getF()){
            return res;
        }
        else return res1;

/*
        iterate(currentWeight,F,1,x,result);
        iterate(currentWeight,F,2,x,result);
        iterate(currentWeight,F,2,x,result);
        iterate(currentWeight,F,0,x,result);
*/
    }

    public class Result{ //opt vector, F max
        private int[] optVector;
        private int maxF;

        public Result(int[] vector,int sum) {
            this.optVector = vector;
            this.maxF = sum;
        }
        public Result() {
            this.optVector = new int[weights.length];
            this.maxF = 0;
        }

        public Result(Result r) {
            this.optVector = r.getX();
            this.maxF = r.getF();
        }
        private int getF(){
            return maxF;
        }

        private int[] getX(){
            return optVector;
        }

        private void setXF(int []vec,int s){
            this.optVector = vec;
            this.maxF = s;
        }
        @Override
        public String toString() {
            StringBuilder vec = new StringBuilder("( ");
            for (int j : optVector) {
                vec.append(j).append(" ");
            }
            vec.append(")");
            return "F: " + maxF + ", opt vector: " + vec;
        }
    }


}