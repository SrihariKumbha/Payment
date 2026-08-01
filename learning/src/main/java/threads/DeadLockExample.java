package threads;

    class Paper{
        public synchronized void writeWithPaperAndPen(Pen pen){
            System.out.println(Thread.currentThread().getName()+"is using paper" +this+" and trying to get Paper");
            pen.finishWriting();
        }

        public synchronized void finishWriting(){
            System.out.println(Thread.currentThread().getName()+"finishWriting paper");
        }
    }

    class Pen{
        public synchronized void writeWithPenAndPaper(Paper paper){
            System.out.println(Thread.currentThread().getName()+"is using Pen" +this+" and trying to get Paper");
            paper.finishWriting();
        }
        public synchronized void finishWriting(){
            System.out.println(Thread.currentThread().getName()+"finishWriting paper");
        }
    }

    class Task1 implements Runnable{
        private Paper paper;
        private Pen pen;
        public Task1(Paper paper, Pen pen){
            this.paper=paper;
            this.pen=pen;
        }

        @Override
        public void run() {
            synchronized (paper){
            pen.writeWithPenAndPaper(paper); //thread locks pen and tries to lock the paper
        }}
    }

    class Task2 implements Runnable{
        private Pen pen;
        private Paper paper;
        public Task2(Pen pen, Paper paper ){
            this.pen=pen;
            this.paper=paper;

        }

        @Override
        public void run() {
            paper.writeWithPaperAndPen(pen); // thread 2 locks the paper and tries to lock paper
        }
    }

public class DeadLockExample {
    public static void main(String[] args) {
        Paper paper=new Paper();
        Pen pen = new Pen();
        Thread thread1=new Thread(new Task1(paper, pen));
        Thread thread2=new Thread(new Task2(pen, paper));

        thread1.start();
        thread2.start();

    }


}
