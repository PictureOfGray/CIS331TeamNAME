
USE javauser;


INSERT INTO Role (RoleID, RoleName) VALUES
(1, 'Buyer'),
(2, 'Seller'),
(3, 'Admin');


INSERT INTO Category (CategoryID, CategoryName, Description) VALUES
(1, 'Books', 'Books and literature'),
(2, 'Sports', 'Sporting goods'),
(3, 'Office', 'Office supplies'),
(4, 'Misc', 'Miscellaneous items');


INSERT INTO User_Account
(UserID, RoleID, Username, FirstName, LastName, Email, Phone, IsActive)
VALUES
(1, 2, 'Laura', 'Laura', 'User', 'laura@test.com', '5551111111', TRUE),
(2, 1, 'Tyler', 'Tyler', 'User', 'tyler@test.com', '5552222222', TRUE),
(3, 1, 'Colin', 'Colin', 'User', 'colin@test.com', '5553333333', TRUE),
(4, 3, 'Admin', 'Admin', 'User', 'admin@test.com', '5554444444', TRUE);


INSERT INTO Item
(ItemID, SellerID, CategoryID, Title, Description,
 StartingPrice, ItemStatus, CloseDate)
VALUES
(1, 1, 4, 'lorem', 'ipsum dolor sit amet',
 21.99, 'OPEN', '2026-12-06'),

(2, 1, 4, 'Sisyphus''s bolder',
 'imagines him happy',
 5.00, 'OPEN', '2006-04-05'),

(3, 1, 1,
 'Where the Sidewalk Ends',
 'by Shel Silverstein',
 100.79, 'CLOSED', '2001-03-30'),

(4, 1, 2,
 'Basketball',
 'Orange and Round',
 10.00, 'OPEN', '2026-11-30'),

(5, 1, 3,
 'Pen',
 'Writing Utensil',
 100.00, 'OPEN', '2026-12-01');


INSERT INTO Bid
(BidID, BuyerID, ItemID, BidAmount, BidTime)
VALUES
(1, 2, 1, 21.99, NOW()),
(2, 3, 2, 5.00, NOW()),
(3, 2, 3, 100.79, NOW()),
(4, 2, 4, 10.00, NOW()),
(5, 2, 5, 100.00, NOW());


INSERT INTO Sale
(SaleID, WinningBidID, SaleDate)
VALUES
(1, 3, '2001-03-30');


INSERT INTO Payment_Plan
(PlanID, SaleID, PlanType, TermMonths,
 MonthlyInterestRate, StartDate)
VALUES
(1, 1, 'Standard', 24,
 0.0050, '2001-03-30');


INSERT INTO Payment
(PaymentID, PlanID, InstallmentNo,
 DueDate, PrincipalDue, InterestDue,
 AmountPaid, PaidDate)
VALUES
(1, 1, 1,
 '2001-04-30',
 50.00,
 6.00,
 56.00,
 '2001-04-30');


INSERT INTO PotentialSeller
(PotentialSellerID, Name, PhoneNumber,
 EmailAddress, Notes, ReferringUserID)
VALUES
(1, 'Sam Lee', '555-1234',
 'sam@email.com',
 'Has a coin collection, a few rare 1800s pieces',
 1);
