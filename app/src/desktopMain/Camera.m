#import <AppKit/AppKit.h>
#import <Quartz/Quartz.h>
#import <AVFoundation/AVFoundation.h>

// Run the system camera panel outside the JVM's AppKit event loop.
int main(int argc, const char *argv[]) {
    @autoreleasepool {
        if (argc != 2 || ![AVCaptureDevice defaultDeviceWithMediaType:AVMediaTypeVideo]) return 1;
        [NSApplication sharedApplication];
        [NSApp setActivationPolicy:NSApplicationActivationPolicyAccessory];
        [NSApp activate];
        IKPictureTaker *panel = [IKPictureTaker pictureTaker];
        [panel setValue:@YES forKey:IKPictureTakerAllowsVideoCaptureKey];
        [panel setValue:@NO forKey:IKPictureTakerAllowsFileChoosingKey];
        [panel setValue:@NO forKey:IKPictureTakerShowRecentPictureKey];
        [panel setValue:@NO forKey:IKPictureTakerUpdateRecentPictureKey];
        [panel setValue:@NO forKey:IKPictureTakerShowAddressBookPictureKey];
        if ([panel runModal] != NSModalResponseOK) return 2;
        NSImage *photo = [panel outputImage];
        if (!photo) return 1;
        NSBitmapImageRep *bitmap = [NSBitmapImageRep imageRepWithData:photo.TIFFRepresentation];
        NSData *bytes = [bitmap representationUsingType:NSBitmapImageFileTypeJPEG
            properties:@{NSImageCompressionFactor: @0.92}];
        NSString *path = [NSString stringWithUTF8String:argv[1]];
        return [bytes writeToFile:path options:NSDataWritingWithoutOverwriting error:nil] ? 0 : 1;
    }
}
