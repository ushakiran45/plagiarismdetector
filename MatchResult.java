import java.util.Map;
public class MatchResult {
    public double kmprate;
    public double rkrate;
    public double lcsrate;
    public double cosinerate;
    public double levenshteinrate;
    public long executiontimems;
    public Map<String, Integer> filematchcounts;
}
