import java.util.*;

public class StockPriceFeed {

    private final Map<Integer, Integer> stockPrices; 
    private final PriorityQueue<Map.Entry<Integer, Integer>> maxHeap; // for top K stocks
    private final PriorityQueue<Integer> minHeap; // min heap for larger half of prices
    private final PriorityQueue<Integer> maxPriceHeap; // maxheap for smaller half of prices

    public StockPriceFeed() {
        stockPrices = new HashMap<>();
        maxHeap = new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());
        minHeap = new PriorityQueue<>(); // default MinHeap
        maxPriceHeap = new PriorityQueue<>((a, b) -> b - a); // MaxHeap
    }

    public void updatePrice(int stockID, int newPrice) {
        // remove old price if it exists
        if (stockPrices.containsKey(stockID)) {
            int oldPrice = stockPrices.get(stockID);
            removeFromHeaps(oldPrice);
        }

        // add the new price
        stockPrices.put(stockID, newPrice);
        addToHeaps(newPrice);
    }

    //  get the current price of a stock
    public int getCurrentPrice(int stockID) {
        return stockPrices.getOrDefault(stockID, -1); // retrun price if exits, else return -1   
        }

    // get the top K stocks with the highest prices
    public List<Integer> getTopKStocks(int K) {
        maxHeap.clear(); // clear before use , may be used before thats why
        maxHeap.addAll(stockPrices.entrySet()); // add priority vice 

        List<Integer> topKStocks = new ArrayList<>();
        while (!maxHeap.isEmpty() && K > 0) {
            topKStocks.add(maxHeap.poll().getKey());
            K--;
        }
        return topKStocks;
    }

    // median price of all stocks
    public double getMedianPrice() {
        if (maxPriceHeap.size() > minHeap.size()) { // median value must be top value of the greater heap
            return maxPriceHeap.peek();  
        } else if (minHeap.size() > maxPriceHeap.size()) {
            return minHeap.peek();
        } else {  // if both the minheap and maxheap are equal then average value of both heaps top value is median
            return (maxPriceHeap.peek() + minHeap.peek()) / 2.0;
        }
    }

    // Add price to heaps for median calculation (it's a helper function ) used in price update
    private void addToHeaps(int price) {
        if (maxPriceHeap.isEmpty() || price <= maxPriceHeap.peek()) {
            maxPriceHeap.add(price);
        } else {
            minHeap.add(price);
        }
        balanceHeaps();
    }

    // Remove price from heaps (it's a helper function ) used in price update
    private void removeFromHeaps(int price) {
        if (!maxPriceHeap.isEmpty() && price <= maxPriceHeap.peek()) {
            maxPriceHeap.remove(price);
        } else if (!minHeap.isEmpty()) {
            minHeap.remove(price);
        }
        balanceHeaps();
    }

    // Balance heaps to maintain median property (helper to keep the heaps balanced)
    private void balanceHeaps() {
        if (maxPriceHeap.size() > minHeap.size() + 1) {
            minHeap.add(maxPriceHeap.poll());
        } else if (minHeap.size() > maxPriceHeap.size()) {
            maxPriceHeap.add(minHeap.poll());
        }
    }
    
    public static void main(String[] args) {
        StockPriceFeed spFeed = new StockPriceFeed();

        //Scenario #1
        System.out.println("The Testing under the Scenario #1");
        for(int i=0 ; i<=1000 ; i++){
            spFeed.updatePrice(i, i*3);
        }
        System.out.println("1000 input update successfully done.");
        System.out.println();

        //Scenario #2
        System.out.println("The Testing under the Scenario #2");
        for(int i=1 ; i<=1000000 ; i++){ // decrease the value of i if it does not run in your system.
            spFeed.updatePrice(i, i+5);
        }
        System.out.println("after the update of 1000000 id the top 10 ids are : ");
        System.out.println(spFeed.getTopKStocks(10));
        System.out.println();
        
        //Scenario #3
        System.out.println("The Testing under the Scenario #3");
        // the edge case for non existing id
        System.out.println("The price of 100000001 id (which does not exists) is : "+spFeed.getCurrentPrice(1000001));
        System.out.println("before 500000 update the median is : "+spFeed.getMedianPrice());
        for(int i=1 ; i<=500000 ; i++){
            spFeed.updatePrice(i, i+2);
        }
        System.out.println("After 500000 update the median is : "+spFeed.getMedianPrice());

    }

     

}
