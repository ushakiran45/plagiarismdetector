import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
public class AlgorithmEngine{
    public static class TrieNode{
        Map<Character,TrieNode> children=new HashMap<>();
        boolean isEndOfWord;
    }
    public static TrieNode stopwordtrie=new TrieNode();
    static{
        String[] stopwords={"the","a","an","is","are","was","were","and","or","but","in","on","at","to","for","of","with","by","as","it","that","this","which"};
        for(String word:stopwords){
            TrieNode current=stopwordtrie;
            for (char c:word.toCharArray()){
                current.children.putIfAbsent(c, new TrieNode());
                current=current.children.get(c);
            }
            current.isEndOfWord=true;
        }
    }
    public static boolean isstopword(String word){
        TrieNode current=stopwordtrie;
        for(char c:word.toCharArray()) {
            TrieNode node=current.children.get(c);
            if(node==null) return false;
            current=node;
        }
        return current.isEndOfWord;
    }
    public static String preprocess(String text){
        String raw=text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
        StringBuilder sb=new StringBuilder();
        for(String w:raw.split("\\s+")){
            if(!w.isEmpty()&& !isstopword(w)) sb.append(w).append(" ");
        }
        return sb.toString().trim();
    }
    public static double computelcs(String[] target, String[] db){
        int m=target.length;
        int n=db.length;
        if(m==0||n==0) return 0.0;
        int[][] dp=new int[m+1][n+1];
        for(int i=1;i<=m;i++) {
            for(int j=1;j<=n;j++){
                if(target[i-1].equals(db[j-1])){
                    dp[i][j] = dp[i-1][j-1] + 1;
                }
                else{
                    dp[i][j]=Math.max(dp[i-1][j], dp[i][j-1]);
                }
            }
        }
        return (double) dp[m][n] / m;
    }
    public static double computecosinesimilarity(String[] target, String[] db){
        if(target.length==0||db.length==0) return 0.0;
        Map<String, Integer> tftarget=new HashMap<>();
        Map<String, Integer> tfdb=new HashMap<>();
        Set<String> vocab=new HashSet<>();
        for(String w:target){
            tftarget.put(w, tftarget.getOrDefault(w, 0)+1);
            vocab.add(w);
        }
        for(String w:db) {
            tfdb.put(w, tfdb.getOrDefault(w, 0)+1);
            vocab.add(w);
        }
        double dotProduct=0.0;
        double normtarget=0.0;
        double normdb=0.0;
        for (String w:vocab){
            int f1=tftarget.getOrDefault(w, 0);
            int f2=tfdb.getOrDefault(w, 0);
            dotProduct+=f1*f2;
            normtarget+=f1*f1;
            normdb+=f2*f2;
        }
        if(normtarget==0||normdb==0) return 0.0;
        return dotProduct / (Math.sqrt(normtarget) * Math.sqrt(normdb));
    }
    public static double computelevenshteinsimilarity(String[] target, String[] db){
        int m=target.length;
        int n=db.length;
        if(m==0&& n==0) return 1.0;
        if(m==0||n==0) return 0.0;
        int[][] dp=new int[m+1][n+1];
        for(int i=0;i<=m;i++) dp[i][0] = i;
        for(int j=0;j<=n;j++) dp[0][j] = j;
        for(int i=1;i<=m;i++){
            for(int j=1;j<=n;j++) {
                int cost=target[i-1].equals(db[j-1])?0:1;
                dp[i][j]=Math.min(Math.min(
                    dp[i-1][j]+1,
                    dp[i][j-1]+1),
                    dp[i-1][j-1]+cost
                );
            }
        }
        int maxlen=Math.max(m, n);
        return 1.0-((double) dp[m][n]/maxlen);
    }
    public static List<String> createChunks(String text, int nwords){
        String[] words=text.split("\\s+");
        List<String> chunks=new java.util.ArrayList<>();
        for(int i=0;i<=words.length-nwords;i++) {
            StringBuilder sb=new StringBuilder();
            for(int j=0;j<nwords;j++)
                sb.append(words[i+j]).append(" ");
            chunks.add(sb.toString().trim());
        }
        if(chunks.isEmpty()&&words.length > 0)
            chunks.add(text);
        return chunks;
    }
    public static boolean kmpSearch(String pattern, String text){
        if(pattern.isEmpty()||text.isEmpty())
            return false;
        int m=pattern.length();
        int n=text.length();
        int[] lps=new int[m];
        computelpsarray(pattern, m, lps);
        int i=0,j=0;
        while(i<n){
            if(pattern.charAt(j)==text.charAt(i)){
                j++;
                i++;
            }
            if(j==m)
                return true;
            else if(i<n&&pattern.charAt(j)!=text.charAt(i)){
                if(j!=0)
                    j=lps[j-1];
                else
                    i++;
            }
        }
        return false;
    }
    public static void computelpsarray(String pat, int m, int[] lps){
        int len=0,i=1;
        lps[0]=0;
        while(i<m) {
            if(pat.charAt(i)==pat.charAt(len)){
                len++;
                lps[i]=len;
                i++;
            } 
            else{
                if(len!=0){
                    len=lps[len-1];
                }
                else{
                    lps[i]=len;
                    i++;
                }
            }
        }
    }
    public static boolean rabinkarpsearch(String pattern, String text) {
        if(pattern.isEmpty()||text.isEmpty())
            return false;
        int m=pattern.length();
        int n=text.length();
        if(m>n)
            return false;
        int p=0,t=0,h=1,d=256,q=101;
        for(int i=0;i<m-1; i++)
            h=(h*d) %q;
        for(int i=0;i<m; i++) {
            p=(d*p+pattern.charAt(i))%q;
            t=(d*t+text.charAt(i))%q;
        }
        for(int i=0;i<=n-m;i++){
            if(p==t) {
                boolean match=true;
                for(int j=0;j<m;j++){
                    if(text.charAt(i+j)!=pattern.charAt(j)){
                        match=false;
                        break;
                    }
                }
                if(match)
                    return true;
            }
            if(i<n-m){
                t=(d*(t-text.charAt(i)*h)+text.charAt(i + m))%q;
                if(t<0)
                    t=(t+q);
            }
        }
        return false;
    }
    public static int hashstring(String s, int d, int q) {
        int p=0;
        int m=s.length();
        for(int i=0;i<m;i++) {
            p=(d*p+ s.charAt(i))%q;
        }
        return p;
    }
}
