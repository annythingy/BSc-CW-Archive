--index only overall rating in Hotels, as this column would often be used for selection or sorting queries
CREATE INDEX idx_ovrrating ON Hotels (overallRating);
--review indexes are picked based on the most typically used attributes, again for quickly organising the data
CREATE INDEX idx_hotelid ON Reviews (hotelID);
CREATE INDEX idx_author ON Reviews (author);
CREATE INDEX idx_date ON Reviews (date);
CREATE INDEX idx_overall ON Reviews (overall);