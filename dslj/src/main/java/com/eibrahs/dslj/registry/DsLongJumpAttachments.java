package com.eibrahs.dslj.registry;

import com.eibrahs.dslj.DsLongJump;
import com.eibrahs.dslj.attachment.LongJump;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class DsLongJumpAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DsLongJump.ModId);
    public static final Supplier<AttachmentType<LongJump>> LONG_JUMP = ATTACHMENT_TYPES.register(
        "long_jump", ()->AttachmentType.builder(LongJump::createDefault)
                    .serialize(LongJump.CODEC)
                    .sync(LongJump.STREAM_CODEC)
                    .copyOnDeath()
                    .build()
    );
}
