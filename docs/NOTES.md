
learnings
micrometer
project structuring and adapter designs hexagonal architecture
    


The /submit endpoint doesn't completely follow the ieee spec for creating resources
It should return a 202 created response with a link to the resource
The current messaging returned however is useful and a conscious API decision.

Trying to use hexagonal architecture
We have the adapter package that contains all the classes involved in turning external data (from the outside world), 
into domain objects. This includes REST data and event data. 
https://docs.tuturuuu.com/platform/architecture/system-design/hexagonal-architecture



TODO
diagram the adapters converting via mapper to input object 
processTransaction service method should return domain obj instead of response DTO
java docs for helper classes, any new class
finish tests


specific imports?
mapper componentModel?
gradle depend let spring decide version?

transactionService -> "Calculated total ({}) doesn't match provided total ({})". should do something else?







