package com.smarthomemanager.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.smarthomemanager.app.data.local.dao.ActivityLogDao;
import com.smarthomemanager.app.data.local.dao.AssetDao;
import com.smarthomemanager.app.data.local.dao.ElectricityDao;
import com.smarthomemanager.app.data.local.dao.FloorDao;
import com.smarthomemanager.app.data.local.dao.HomeDao;
import com.smarthomemanager.app.data.local.dao.InvitationDao;
import com.smarthomemanager.app.data.local.dao.MemberDao;
import com.smarthomemanager.app.data.local.dao.OperationsDao;
import com.smarthomemanager.app.data.local.dao.RoomDao;
import com.smarthomemanager.app.data.local.dao.SyncQueueDao;
import com.smarthomemanager.app.data.local.dao.UserDao;
import com.smarthomemanager.app.data.local.entity.ActivityLogEntity;
import com.smarthomemanager.app.data.local.entity.ApplianceEntity;
import com.smarthomemanager.app.data.local.entity.AssetEntity;
import com.smarthomemanager.app.data.local.entity.DocumentEntity;
import com.smarthomemanager.app.data.local.entity.ElectricityBillEntity;
import com.smarthomemanager.app.data.local.entity.ExpenseEntity;
import com.smarthomemanager.app.data.local.entity.FloorEntity;
import com.smarthomemanager.app.data.local.entity.HomeEntity;
import com.smarthomemanager.app.data.local.entity.InvitationEntity;
import com.smarthomemanager.app.data.local.entity.MaintenanceEntity;
import com.smarthomemanager.app.data.local.entity.MemberEntity;
import com.smarthomemanager.app.data.local.entity.MeterEntity;
import com.smarthomemanager.app.data.local.entity.MeterReadingEntity;
import com.smarthomemanager.app.data.local.entity.NotificationEntity;
import com.smarthomemanager.app.data.local.entity.RepairEntity;
import com.smarthomemanager.app.data.local.entity.RoomEntity;
import com.smarthomemanager.app.data.local.entity.SyncQueueEntity;
import com.smarthomemanager.app.data.local.entity.TaskEntity;
import com.smarthomemanager.app.data.local.entity.UserEntity;

@Database(
        entities = {
                UserEntity.class,
                SyncQueueEntity.class,
                HomeEntity.class,
                FloorEntity.class,
                RoomEntity.class,
                MemberEntity.class,
                InvitationEntity.class,
                ActivityLogEntity.class,
                AssetEntity.class,
                MeterEntity.class,
                MeterReadingEntity.class,
                ElectricityBillEntity.class,
                ApplianceEntity.class,
                MaintenanceEntity.class,
                RepairEntity.class,
                TaskEntity.class,
                ExpenseEntity.class,
                DocumentEntity.class,
                NotificationEntity.class
        },
        version = 3,
        exportSchema = true
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final String DB_NAME = "smart_home_manager.db";
    private static volatile AppDatabase instance;

    public abstract UserDao userDao();
    public abstract SyncQueueDao syncQueueDao();
    public abstract HomeDao homeDao();
    public abstract FloorDao floorDao();
    public abstract RoomDao roomDao();
    public abstract MemberDao memberDao();
    public abstract InvitationDao invitationDao();
    public abstract ActivityLogDao activityLogDao();
    public abstract AssetDao assetDao();
    public abstract ElectricityDao electricityDao();
    public abstract OperationsDao operationsDao();

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `homes` ("
                    + "`homeId` TEXT NOT NULL, `ownerId` TEXT NOT NULL, `homeName` TEXT NOT NULL, "
                    + "`homeType` TEXT NOT NULL, `address` TEXT NOT NULL, `city` TEXT NOT NULL, "
                    + "`state` TEXT NOT NULL, `pinCode` TEXT NOT NULL, `country` TEXT NOT NULL, "
                    + "`floorsCount` INTEGER NOT NULL, `roomsCount` INTEGER NOT NULL, "
                    + "`constructionYear` INTEGER, `carpetArea` REAL, `imageUrl` TEXT, "
                    + "`ownershipType` TEXT NOT NULL, `electricityInfo` TEXT, `status` TEXT NOT NULL, "
                    + "`createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, "
                    + "`syncStatus` TEXT NOT NULL, PRIMARY KEY(`homeId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `floors` ("
                    + "`floorId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `floorName` TEXT NOT NULL, "
                    + "`floorNumber` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`floorId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `rooms` ("
                    + "`roomId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `floorId` TEXT NOT NULL, "
                    + "`roomName` TEXT NOT NULL, `roomType` TEXT NOT NULL, `description` TEXT, "
                    + "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`roomId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `home_members` ("
                    + "`homeId` TEXT NOT NULL, `userId` TEXT NOT NULL, `displayName` TEXT NOT NULL, "
                    + "`email` TEXT NOT NULL, `role` TEXT NOT NULL, `permissionsBits` TEXT NOT NULL, "
                    + "`invitationStatus` TEXT NOT NULL, `joinedAt` INTEGER NOT NULL, `invitedBy` TEXT, "
                    + "PRIMARY KEY(`homeId`, `userId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `invitations` ("
                    + "`invitationId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `homeName` TEXT NOT NULL, "
                    + "`inviteeEmail` TEXT NOT NULL, `role` TEXT NOT NULL, `permissionsBits` TEXT NOT NULL, "
                    + "`invitedBy` TEXT NOT NULL, `invitedByName` TEXT NOT NULL, `status` TEXT NOT NULL, "
                    + "`expiresAt` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`invitationId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `activity_logs` ("
                    + "`logId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `userId` TEXT NOT NULL, "
                    + "`action` TEXT NOT NULL, `entityType` TEXT NOT NULL, `entityId` TEXT NOT NULL, "
                    + "`details` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`logId`))");
        }
    };

    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `assets` ("
                    + "`assetId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `assetName` TEXT NOT NULL, "
                    + "`category` TEXT NOT NULL, `brand` TEXT NOT NULL, `modelNumber` TEXT NOT NULL, "
                    + "`serialNumber` TEXT NOT NULL, `description` TEXT, `purchaseDate` INTEGER NOT NULL, "
                    + "`purchasePricePaise` INTEGER NOT NULL, `estimatedValuePaise` INTEGER NOT NULL, "
                    + "`warrantyStart` INTEGER NOT NULL, `warrantyEnd` INTEGER NOT NULL, `supplier` TEXT, "
                    + "`roomId` TEXT, `floorId` TEXT, `condition` TEXT NOT NULL, `imageUrl` TEXT, "
                    + "`invoiceUrl` TEXT, `warrantyDocUrl` TEXT, `maintenanceFrequencyDays` INTEGER NOT NULL, "
                    + "`lastMaintenanceDate` INTEGER NOT NULL, `nextMaintenanceDate` INTEGER NOT NULL, "
                    + "`notes` TEXT, `status` TEXT NOT NULL, `createdBy` TEXT NOT NULL, "
                    + "`createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`assetId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `meters` ("
                    + "`meterId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `provider` TEXT NOT NULL, "
                    + "`consumerNumber` TEXT NOT NULL, `meterNumber` TEXT NOT NULL, `meterType` TEXT NOT NULL, "
                    + "`connectionType` TEXT NOT NULL, `sanctionedLoadKw` REAL NOT NULL, "
                    + "`tariffCategory` TEXT NOT NULL, `billingCycle` TEXT NOT NULL, "
                    + "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`meterId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `meter_readings` ("
                    + "`readingId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `meterId` TEXT NOT NULL, "
                    + "`previousReading` REAL NOT NULL, `currentReading` REAL NOT NULL, "
                    + "`unitsConsumed` REAL NOT NULL, `readingDate` INTEGER NOT NULL, "
                    + "`readingImageUrl` TEXT, `readingType` TEXT NOT NULL, `meterResetAuthorized` INTEGER NOT NULL, "
                    + "`notes` TEXT, `createdBy` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`readingId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `electricity_bills` ("
                    + "`billId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `meterId` TEXT NOT NULL, "
                    + "`billNumber` TEXT NOT NULL, `billingPeriodStart` INTEGER NOT NULL, "
                    + "`billingPeriodEnd` INTEGER NOT NULL, `unitsConsumed` REAL NOT NULL, "
                    + "`energyChargesPaise` INTEGER NOT NULL, `fixedChargesPaise` INTEGER NOT NULL, "
                    + "`taxesPaise` INTEGER NOT NULL, `additionalChargesPaise` INTEGER NOT NULL, "
                    + "`subsidyPaise` INTEGER NOT NULL, `totalAmountPaise` INTEGER NOT NULL, "
                    + "`dueDate` INTEGER NOT NULL, `paymentStatus` TEXT NOT NULL, `paymentDate` INTEGER NOT NULL, "
                    + "`billDocumentUrl` TEXT, `estimated` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`billId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `appliances` ("
                    + "`applianceId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `name` TEXT NOT NULL, "
                    + "`applianceType` TEXT NOT NULL, `brand` TEXT NOT NULL, `model` TEXT NOT NULL, "
                    + "`serialNumber` TEXT NOT NULL, `roomId` TEXT, `purchaseDate` INTEGER NOT NULL, "
                    + "`purchasePricePaise` INTEGER NOT NULL, `warrantyEnd` INTEGER NOT NULL, "
                    + "`installationDate` INTEGER NOT NULL, `serviceProvider` TEXT, `serviceContact` TEXT, "
                    + "`serviceIntervalDays` INTEGER NOT NULL, `lastServiceDate` INTEGER NOT NULL, "
                    + "`nextServiceDate` INTEGER NOT NULL, `condition` TEXT NOT NULL, `imageUrl` TEXT, "
                    + "`notes` TEXT, `status` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`applianceId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `maintenance_records` ("
                    + "`maintenanceId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `assetId` TEXT, "
                    + "`applianceId` TEXT, `title` TEXT NOT NULL, `category` TEXT NOT NULL, "
                    + "`description` TEXT, `scheduledDate` INTEGER NOT NULL, `completedDate` INTEGER NOT NULL, "
                    + "`frequency` TEXT NOT NULL, `assignedTo` TEXT, `serviceProvider` TEXT, "
                    + "`estimatedCostPaise` INTEGER NOT NULL, `actualCostPaise` INTEGER NOT NULL, "
                    + "`status` TEXT NOT NULL, `receiptUrl` TEXT, `notes` TEXT, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`maintenanceId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `repairs` ("
                    + "`repairId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `assetId` TEXT, `applianceId` TEXT, "
                    + "`problemTitle` TEXT NOT NULL, `description` TEXT, `reportedDate` INTEGER NOT NULL, "
                    + "`category` TEXT NOT NULL, `technicianName` TEXT, `technicianPhone` TEXT, "
                    + "`serviceCenter` TEXT, `diagnosis` TEXT, `partsReplaced` TEXT, "
                    + "`labourCostPaise` INTEGER NOT NULL, `partsCostPaise` INTEGER NOT NULL, "
                    + "`additionalCostPaise` INTEGER NOT NULL, `totalCostPaise` INTEGER NOT NULL, "
                    + "`repairDate` INTEGER NOT NULL, `completionDate` INTEGER NOT NULL, "
                    + "`repairWarrantyEnd` INTEGER NOT NULL, `receiptUrl` TEXT, `status` TEXT NOT NULL, "
                    + "`reportedBy` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`repairId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `household_tasks` ("
                    + "`taskId` TEXT NOT NULL, `seriesId` TEXT NOT NULL, `homeId` TEXT NOT NULL, "
                    + "`title` TEXT NOT NULL, `description` TEXT, `category` TEXT NOT NULL, "
                    + "`priority` TEXT NOT NULL, `assignedTo` TEXT, `startDate` INTEGER NOT NULL, "
                    + "`dueDate` INTEGER NOT NULL, `dueTime` TEXT, `recurrence` TEXT NOT NULL, "
                    + "`status` TEXT NOT NULL, `completionDate` INTEGER NOT NULL, `completionNotes` TEXT, "
                    + "`createdBy` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`taskId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `expenses` ("
                    + "`expenseId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `category` TEXT NOT NULL, "
                    + "`description` TEXT NOT NULL, `amountPaise` INTEGER NOT NULL, `paymentDate` INTEGER NOT NULL, "
                    + "`paymentMethod` TEXT NOT NULL, `vendor` TEXT, `assetId` TEXT, `repairId` TEXT, "
                    + "`maintenanceId` TEXT, `receiptUrl` TEXT, `paymentStatus` TEXT NOT NULL, `notes` TEXT, "
                    + "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`expenseId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `documents` ("
                    + "`documentId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `fileName` TEXT NOT NULL, "
                    + "`fileType` TEXT NOT NULL, `storagePath` TEXT NOT NULL, `downloadUrl` TEXT NOT NULL, "
                    + "`category` TEXT NOT NULL, `linkedEntityType` TEXT, `linkedEntityId` TEXT, "
                    + "`uploadedBy` TEXT NOT NULL, `uploadedAt` INTEGER NOT NULL, PRIMARY KEY(`documentId`))");
            db.execSQL("CREATE TABLE IF NOT EXISTS `notifications` ("
                    + "`notificationId` TEXT NOT NULL, `homeId` TEXT NOT NULL, `title` TEXT NOT NULL, "
                    + "`message` TEXT NOT NULL, `notificationType` TEXT NOT NULL, `relatedEntityId` TEXT, "
                    + "`recipientId` TEXT NOT NULL, `read` INTEGER NOT NULL, `scheduledAt` INTEGER NOT NULL, "
                    + "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`notificationId`))");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME
                            )
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                            .build();
                }
            }
        }
        return instance;
    }
}
