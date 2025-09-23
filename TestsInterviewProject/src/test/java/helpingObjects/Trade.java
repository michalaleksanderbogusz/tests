package helpingObjects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Trade {
    public String timestamp;
    public String symbol;
    public String trdMatchID;
    public Double price;
    public Integer size;
    public String side;
    public String tickDirection;
    public String grossValue;
    public String ticketDirection;
    public String homeNotional;
}